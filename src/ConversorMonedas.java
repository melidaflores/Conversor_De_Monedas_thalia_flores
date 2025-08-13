import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConversorMonedas {
    private static final String API_KEY = "f09be06dca817b34dd87a114";
    private static final String URL_BASE = "https://v6.exchangerate-api.com/v6/";
    private static final String HISTORIAL_FILE = "historial.json";
    private static final List<RegistroConversion> historial = new ArrayList<>();
    private static final Scanner lectura = new Scanner(System.in);
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Clase para registrar cada conversión
    static class RegistroConversion {
        String monedaOrigen;
        String monedaDestino;
        double valorEntrada;
        double valorSalida;
        double tasa;
        String fecha;

        public RegistroConversion(String monedaOrigen, String monedaDestino, double valorEntrada,
                                  double valorSalida, double tasa) {
            this.monedaOrigen = monedaOrigen;
            this.monedaDestino = monedaDestino;
            this.valorEntrada = valorEntrada;
            this.valorSalida = valorSalida;
            this.tasa = tasa;
            this.fecha = LocalDateTime.now().format(formatter);
        }

        @Override
        public String toString() {
            return String.format("➡  %.2f %s → %.2f %s (Tasa: %.4f) | %s",
                    valorEntrada, monedaOrigen, valorSalida, monedaDestino, tasa, fecha);
        }
    }

    public static void main(String[] args) {
        cargarHistorial();

        System.out.println("***************");
        System.out.println("  Bienvenido al Conversor de Monedas banco de Thalia ");
        System.out.println("***************");

        while (true) {
            mostrarMenu();
            String opcion = lectura.nextLine().trim();

            switch (opcion) {
                case "1": case "2":  // USD ↔ ARS
                case "3": case "4":  // USD ↔ BRL
                case "5": case "6":  // USD ↔ COP
                case "7": case "8":  // USD ↔ EUR
                case "9": case "10": // USD ↔ GBP
                case "11": case "12": // USD ↔ JPY
                case "13": case "14": // USD ↔ MXN
                case "15": case "16": // ARS ↔ MXN
                case "17": case "18": // BRL ↔ MXN
                case "19": case "20": // COP ↔ MXN
                    procesarConversion(opcion);
                    break;
                case "21":
                    mostrarHistorial();
                    break;
                case "22":
                    exportarHistorial();
                    break;
                case "23":
                    limpiarHistorial();
                    break;
                case "24":
                    System.out.println("Gracias por usar el banco de Thalia. ¡Hasta luego! ");
                    guardarHistorial();
                    lectura.close();
                    return;
                default:
                    System.out.println(" Opción inválida. Por favor, elige del 1 al 24.\n");
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           MENÚ DE CONVERSIÓN");
        System.out.println("=".repeat(50));
        System.out.println("1)  USD ➜ ARS   |  2)  ARS ➜ USD");
        System.out.println("3)  USD ➜ BRL   |  4)  BRL ➜ USD");
        System.out.println("5)  USD ➜ COP   |  6)  COP ➜ USD");
        System.out.println("7)  USD ➜ EUR   |  8)  EUR ➜ USD");
        System.out.println("9)  USD ➜ GBP   | 10)  GBP ➜ USD");
        System.out.println("11) USD ➜ JPY  | 12)  JPY ➜ USD");
        System.out.println("13) USD ➜ MXN  | 14)  MXN ➜ USD");
        System.out.println("15) ARS ➜ MXN  | 16)  MXN ➜ ARS");
        System.out.println("17) BRL ➜ MXN  | 18)  MXN ➜ BRL");
        System.out.println("19) COP ➜ MXN  | 20)  MXN ➜ COP");
        System.out.println("21) Ver historial de conversiones");
        System.out.println("22) Exportar historial a JSON");
        System.out.println("23) Limpiar historial");
        System.out.println("24) Salir");
        System.out.print("➡  Elija una opción: ");
    }

    private static void procesarConversion(String opcion) {
        String base = "", target = "";

        switch (opcion) {
            case "1":  base = "USD"; target = "ARS"; break;
            case "2":  base = "ARS"; target = "USD"; break;
            case "3":  base = "USD"; target = "BRL"; break;
            case "4":  base = "BRL"; target = "USD"; break;
            case "5":  base = "USD"; target = "COP"; break;
            case "6":  base = "COP"; target = "USD"; break;
            case "7":  base = "USD"; target = "EUR"; break;
            case "8":  base = "EUR"; target = "USD"; break;
            case "9":  base = "USD"; target = "GBP"; break;
            case "10": base = "GBP"; target = "USD"; break;
            case "11": base = "USD"; target = "JPY"; break;
            case "12": base = "JPY"; target = "USD"; break;
            case "13": base = "USD"; target = "MXN"; break;
            case "14": base = "MXN"; target = "USD"; break;
            case "15": base = "ARS"; target = "MXN"; break;
            case "16": base = "MXN"; target = "ARS"; break;
            case "17": base = "BRL"; target = "MXN"; break;
            case "18": base = "MXN"; target = "BRL"; break;
            case "19": base = "COP"; target = "MXN"; break;
            case "20": base = "MXN"; target = "COP"; break;
            default:
                System.out.println(" Opción no válida.");
                return;
        }

        System.out.print("Ingrese el valor a convertir: ");
        String valorStr = lectura.nextLine().trim();

        try {
            double valor = Double.parseDouble(valorStr);
            double tasa = obtenerTasaDeCambio(base, target);
            double resultado = valor * tasa;

            RegistroConversion registro = new RegistroConversion(base, target, valor, resultado, tasa);
            historial.add(registro);

            System.out.printf("""
                    
                     Conversión exitosa:
                    %.2f %s = %.2f %s
                     Tasa: 1 %s = %.4f %s
                     %s
                    %n""", valor, base, resultado, target, base, tasa, target, registro.fecha);

        } catch (NumberFormatException e) {
            System.out.println(" Valor inválido. Debe ser un número.\n");
        } catch (Exception e) {
            System.out.println(" Error: " + e.getMessage() + "\n");
        }
    }

    private static double obtenerTasaDeCambio(String monedaBase, String monedaObjetivo) throws Exception {
        String url = URL_BASE + API_KEY + "/latest/" + monedaBase;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(java.time.Duration.ofSeconds(15))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 401) {
            throw new RuntimeException(" API Key inválida. Verifica tu clave.");
        } else if (response.statusCode() == 429) {
            throw new RuntimeException(" Demasiadas solicitudes. Espera un momento.");
        } else if (response.statusCode() != 200) {
            throw new RuntimeException(" Error en la API: código " + response.statusCode());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        if (!json.get("result").getAsString().equals("success")) {
            throw new RuntimeException(" Error en la respuesta de la API.");
        }

        JsonObject rates = json.getAsJsonObject("conversion_rates");
        if (!rates.has(monedaObjetivo)) {
            throw new RuntimeException(" Moneda no soportada: " + monedaObjetivo);
        }

        return rates.get(monedaObjetivo).getAsDouble();
    }

    private static void cargarHistorial() {
        try {
            if (Files.exists(Paths.get(HISTORIAL_FILE))) {
                String json = Files.readString(Paths.get(HISTORIAL_FILE));
                Type listType = new TypeToken<ArrayList<RegistroConversion>>(){}.getType();
                historial.addAll(gson.fromJson(json, listType));
                System.out.println(" Historial cargado: " + historial.size() + " conversiones previas.");
            }
        } catch (IOException e) {
            System.out.println("⚠  No se pudo cargar el historial lo siento. Se inicia uno nuevo.");
        }
    }

    private static void guardarHistorial() {
        try (FileWriter writer = new FileWriter(HISTORIAL_FILE)) {
            gson.toJson(historial, writer);
            System.out.println(" Historial guardado en '" + HISTORIAL_FILE + "'");
        } catch (IOException e) {
            System.out.println(" No se pudo guardar el historial: " + e.getMessage());
        }
    }

    private static void mostrarHistorial() {
        System.out.println("\n" + "📜 HISTORIAL DE CONVERSIONES (" + historial.size() + ")");
        System.out.println("—".repeat(70));
        if (historial.isEmpty()) {
            System.out.println(" Aún no has realizado conversiones.");
        } else {
            historial.forEach(System.out::println);
        }
        System.out.println("—".repeat(70));
    }

    private static void exportarHistorial() {
        guardarHistorial();
        System.out.println(" Historial actualizado y guardado en '" + HISTORIAL_FILE + "'");
    }

    private static void limpiarHistorial() {
        System.out.print("¿Estás seguro de limpiar el historial? (sí/no): ");
        String confirm = lectura.nextLine().trim().toLowerCase();
        if (confirm.equals("sí") || confirm.equals("si")) {
            historial.clear();
            new java.io.File(HISTORIAL_FILE).delete();
            System.out.println("🗑  Historial eliminado.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }
}

