package ma.fsbm.msoa.payment.repository;

import ma.fsbm.msoa.payment.config.PaymentConfig;
import ma.fsbm.msoa.payment.model.Payment;
import ma.fsbm.msoa.payment.service.PaymentException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class PaymentRepository {
    private static volatile boolean initialized;
    private static final Object INIT_LOCK = new Object();

    public PaymentRepository() {
        initialize();
    }

    public List<Payment> findAll() {
        String sql = "SELECT id, order_id, amount, method, status, created_at FROM payments ORDER BY id";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Payment> payments = new ArrayList<>();
            while (rows.next()) {
                payments.add(readPayment(rows));
            }
            return payments;
        } catch (SQLException exception) {
            throw databaseError(exception);
        }
    }

    public Optional<Payment> findByOrderId(String orderId) {
        String sql = "SELECT id, order_id, amount, method, status, created_at FROM payments WHERE order_id = ?";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, orderId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readPayment(rows)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw databaseError(exception);
        }
    }

    public Payment createPending(String orderId, BigDecimal amount, String method) {
        String createdAt = Instant.now().toString();
        String sql = "INSERT INTO payments(order_id, amount, method, status, created_at) VALUES (?, ?, ?, 'PENDING', ?)";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, orderId);
            statement.setBigDecimal(2, amount);
            statement.setString(3, method);
            statement.setString(4, createdAt);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Payment(keys.getLong(1), orderId, amount, method, "PENDING", createdAt);
                }
            }
            throw new SQLException("SQLite did not return the inserted payment id");
        } catch (SQLException exception) {
            String message = Objects.toString(exception.getMessage(), "").toLowerCase();
            if (exception.getErrorCode() == 19 || message.contains("unique")) {
                throw new PaymentException(409, "Un paiement existe déjà pour cette commande.");
            }
            throw databaseError(exception);
        }
    }

    public Payment updateStatus(String orderId, String status) {
        String sql = "UPDATE payments SET status = ? WHERE order_id = ?";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, orderId);
            if (statement.executeUpdate() != 1) {
                throw new PaymentException(404, "Paiement introuvable.");
            }
            return findByOrderId(orderId).orElseThrow(() -> new PaymentException(404, "Paiement introuvable."));
        } catch (SQLException exception) {
            throw databaseError(exception);
        }
    }

    private static Payment readPayment(ResultSet row) throws SQLException {
        return new Payment(row.getLong("id"), row.getString("order_id"),
                row.getBigDecimal("amount"), row.getString("method"),
                row.getString("status"), row.getString("created_at"));
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + PaymentConfig.databasePath().toString().replace('\\', '/'));
    }

    private static void initialize() {
        if (initialized) {
            return;
        }
        synchronized (INIT_LOCK) {
            if (initialized) {
                return;
            }
            try {
                Files.createDirectories(PaymentConfig.databasePath().getParent());
                Class.forName("org.sqlite.JDBC");
                try (Connection connection = connection(); Statement statement = connection.createStatement()) {
                    statement.executeUpdate("""
                            CREATE TABLE IF NOT EXISTS payments (
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                order_id TEXT NOT NULL UNIQUE,
                                amount NUMERIC NOT NULL,
                                method TEXT NOT NULL,
                                status TEXT NOT NULL,
                                created_at TEXT NOT NULL
                            )
                            """);
                }
                initialized = true;
            } catch (ClassNotFoundException | SQLException | IOException exception) {
                throw new PaymentException(500, "Impossible d'initialiser la base de données des paiements.");
            }
        }
    }

    private static PaymentException databaseError(SQLException exception) {
        return new PaymentException(500, "Erreur lors de l'accès aux paiements.");
    }
}
