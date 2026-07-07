
    import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



// ek conversion ki details store karta h (history aur receipt ke liye)
class ConversionRecord {
    String base;
    String target;
    double amount;
    double rate;
    double convertedAmount;
    String dateTime;

    public ConversionRecord(String base, String target, double amount, double rate, double convertedAmount) {
        this.base = base;
        this.target = target;
        this.amount = amount;
        this.rate = rate;
        this.convertedAmount = convertedAmount;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        this.dateTime = LocalDateTime.now().format(formatter);
    }
}

public class CurrencyConverter {

    static Scanner scanner = new Scanner(System.in);
    static List<ConversionRecord> history = new ArrayList<>();

    // currency code -> symbol
    static Map<String, String> symbols = new HashMap<>();
    // currency code -> full name
    static Map<String, String> names = new HashMap<>();

    static {
        symbols.put("USD", "$");
        symbols.put("INR", "₹");
        symbols.put("EUR", "€");
        symbols.put("GBP", "£");
        symbols.put("JPY", "¥");
        symbols.put("AUD", "A$");
        symbols.put("CAD", "C$");

        names.put("USD", "US Dollar");
        names.put("INR", "Indian Rupee");
        names.put("EUR", "Euro");
        names.put("GBP", "British Pound");
        names.put("JPY", "Japanese Yen");
        names.put("AUD", "Australian Dollar");
        names.put("CAD", "Canadian Dollar");
    }

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("          CURRENCY CONVERTER");
        System.out.println("========================================");

        boolean running = true;

        while (running) {
            showMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    doConversion();
                    break;
                case "2":
                    showHistory();
                    break;
                case "3":
                    running = false;
                    System.out.println("\nThank you for using Currency Converter!");
                    break;
                default:
                    System.out.println("\nInvalid choice. Please select 1, 2 or 3.");
            }
        }
    }

    static void showMenu() {
        System.out.println("\n========================================");
        System.out.println("1. Convert Currency");
        System.out.println("2. View Conversion History");
        System.out.println("3. Exit");
    }

    // pura conversion flow - list dikhana, input lena, validate karna, convert karna
    static void doConversion() {
        showPopularCurrencies();

        String baseCurrency = readCurrencyCode("Enter base currency code (e.g. USD): ");
        String targetCurrency = readCurrencyCode("Enter target currency code (e.g. INR): ");

        try {
            Map<String, Double> rates = fetchRates(baseCurrency);

            // invalid currency code check - agar rates hi empty aaye to base code galat tha
            if (rates.isEmpty()) {
                System.out.println("\nInvalid base currency code: " + baseCurrency);
                return;
            }
            if (!rates.containsKey(targetCurrency)) {
                System.out.println("\nInvalid target currency code: " + targetCurrency);
                return;
            }

            double rate = rates.get(targetCurrency);
            double amount = readAmount();

            double convertedAmount = amount * rate;

            ConversionRecord record = new ConversionRecord(baseCurrency, targetCurrency, amount, rate, convertedAmount);
            history.add(record);

            printResult(record);
            offerReverseConversion(record);
            offerReceipt(record);

        } catch (Exception e) {
            System.out.println("\nSomething went wrong while fetching the exchange rate.");
            System.out.println("Please check your internet connection or currency codes and try again.");
        }
    }

    // list of popular currencies reference ke liye
    static void showPopularCurrencies() {
        System.out.println("\n---- POPULAR CURRENCIES ----");
        System.out.printf("%-6s %-20s %-6s%n", "Code", "Name", "Symbol");
        for (String code : names.keySet()) {
            System.out.printf("%-6s %-20s %-6s%n", code, names.get(code), symbols.get(code));
        }
    }

    // currency code input leta h, format validate karta h (3 letters)
    static String readCurrencyCode(String prompt) {
        String code;
        while (true) {
            System.out.print(prompt);
            code = scanner.nextLine().trim().toUpperCase();

            if (code.matches("[A-Z]{3}")) {
                return code;
            }
            System.out.println("Please enter a valid 3-letter currency code (e.g. USD, INR, EUR).");
        }
    }

    // amount input leta h, positive number tak loop chalega
    static double readAmount() {
        while (true) {
            System.out.print("Enter amount to convert: ");
            String input = scanner.nextLine().trim();

            try {
                double amount = Double.parseDouble(input);
                if (amount <= 0) {
                    System.out.println("Amount must be greater than zero.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static void printResult(ConversionRecord r) {
        String targetSymbol = symbols.getOrDefault(r.target, r.target);
        String baseName = names.getOrDefault(r.base, r.base);
        String targetName = names.getOrDefault(r.target, r.target);

        System.out.println("\n========================================");
        System.out.println("                RESULT");
        System.out.println("========================================");
        System.out.println("From          : " + r.amount + " " + r.base + " (" + baseName + ")");
        System.out.println("To            : " + targetName + " (" + r.target + ")");
        System.out.println("Exchange Rate : 1 " + r.base + " = " + r.rate + " " + r.target);
        System.out.println("Converted Amt : " + targetSymbol + " " + String.format("%.2f", r.convertedAmount));
        System.out.println("Date/Time     : " + r.dateTime);
    }

    // reverse conversion dikhata h, matlab target -> base
    static void offerReverseConversion(ConversionRecord r) {
        System.out.print("\nDo you want to see the reverse conversion (" + r.target + " -> " + r.base + ")? (Y/N): ");
        String choice = scanner.nextLine().trim().toUpperCase();

        if (choice.equals("Y")) {
            double reverseRate = 1 / r.rate;
            double reverseAmount = r.convertedAmount * reverseRate;
            String baseSymbol = symbols.getOrDefault(r.base, r.base);

            System.out.println("\n---- REVERSE CONVERSION ----");
            System.out.println("Exchange Rate : 1 " + r.target + " = " + String.format("%.6f", reverseRate) + " " + r.base);
            System.out.println("Converted Amt : " + baseSymbol + " " + String.format("%.2f", reverseAmount));
        }
    }

    // receipt chahiye ya nahi puchta h
    static void offerReceipt(ConversionRecord r) {
        System.out.print("\nDo you want a receipt? (Y/N): ");
        String choice = scanner.nextLine().trim().toUpperCase();

        if (choice.equals("Y")) {
            printReceipt(r);
        }
    }

    static void printReceipt(ConversionRecord r) {
        String targetSymbol = symbols.getOrDefault(r.target, r.target);

        System.out.println("\n------- CONVERSION RECEIPT -------");
        System.out.println("Date/Time   : " + r.dateTime);
        System.out.println("Base        : " + r.amount + " " + r.base);
        System.out.println("Target      : " + targetSymbol + " " + String.format("%.2f", r.convertedAmount) + " " + r.target);
        System.out.println("Rate Used   : 1 " + r.base + " = " + r.rate + " " + r.target);
        System.out.println("-----------------------------------");
        System.out.println("     Thank you for using our service");
        System.out.println("-----------------------------------");
    }

    // pura conversion history dikhata h
    static void showHistory() {
        System.out.println("\n========================================");
        System.out.println("          CONVERSION HISTORY");
        System.out.println("========================================");

        if (history.isEmpty()) {
            System.out.println("No conversions yet.");
            return;
        }

        System.out.printf("%-20s %-10s %-10s %-12s %-12s%n", "Date/Time", "From", "To", "Amount", "Converted");
        System.out.println("---------------------------------------------------------------------");

        for (ConversionRecord r : history) {
            System.out.printf("%-20s %-10s %-10s %-12.2f %-12.2f%n",
                    r.dateTime, r.base, r.target, r.amount, r.convertedAmount);
        }
    }

    // API se saare exchange rates fetch karke ek Map me return karta h
    static Map<String, Double> fetchRates(String base) throws Exception {
        String urlString = "https://open.er-api.com/v6/latest/" + base;
        URL url = new URL(urlString);

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();

        return parseRates(response.toString());
    }

    // JSON response me se "rates" object parse karke Map banata h (bina external library ke)
    static Map<String, Double> parseRates(String json) {
        Map<String, Double> rates = new HashMap<>();

        int ratesStart = json.indexOf("\"rates\":{");
        if (ratesStart == -1) {
            return rates;
        }

        int start = ratesStart + "\"rates\":{".length();
        int end = json.indexOf("}", start);
        String ratesBlock = json.substring(start, end);

        Pattern pattern = Pattern.compile("\"([A-Z]{3})\":([0-9.]+)");
        Matcher matcher = pattern.matcher(ratesBlock);

        while (matcher.find()) {
            String code = matcher.group(1);
            double value = Double.parseDouble(matcher.group(2));
            rates.put(code, value);
        }

        return rates;
    }
}
    
