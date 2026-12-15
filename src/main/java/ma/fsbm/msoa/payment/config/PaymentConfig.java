package ma.fsbm.msoa.payment.config;

import java.nio.file.Path;

public final class PaymentConfig {
    private PaymentConfig() {
    }

    public static Path databasePath() {
        String configured = System.getenv().getOrDefault("PAYMENT_DB_PATH", "data/payments.db");
        return Path.of(configured).toAbsolutePath().normalize();
    }

    public static String ordersUrl() {
        return trimTrailingSlash(System.getenv().getOrDefault("ORDERS_URL", "http://localhost:8084"));
    }

    private static String trimTrailingSlash(String value) {
        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
