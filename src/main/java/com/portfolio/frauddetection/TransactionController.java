package com.portfolio.frauddetection;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private static final BigDecimal REVIEW_THRESHOLD = new BigDecimal("1000.00");

    private final JdbcTemplate jdbcTemplate;

    public TransactionController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping
    public RiskDecision assess(@RequestBody TransactionRequest transaction) {
        BigDecimal amount = transaction.amount();
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Amount must be greater than zero");
        }

        RiskDecision result = amount.compareTo(REVIEW_THRESHOLD) >= 0
                ? new RiskDecision("REVIEW", "HIGH_AMOUNT")
                : new RiskDecision("ALLOW", "BELOW_THRESHOLD");

        jdbcTemplate.update(
                "INSERT INTO transactions (amount, decision, reason) VALUES (?, ?, ?)",
                amount, result.decision(), result.reason());

        return result;
    }

    @GetMapping
    public List<SavedTransaction> history() {
        return jdbcTemplate.query("""
                SELECT id, amount, decision, reason, created_at
                FROM transactions
                ORDER BY id DESC
                LIMIT 100
                """, (row, rowNumber) -> new SavedTransaction(
                row.getLong("id"),
                row.getBigDecimal("amount"),
                row.getString("decision"),
                row.getString("reason"),
                row.getObject("created_at", OffsetDateTime.class)));
    }

    public record TransactionRequest(BigDecimal amount) {}

    public record RiskDecision(String decision, String reason) {}

    public record SavedTransaction(
            long id, BigDecimal amount, String decision, String reason,
            OffsetDateTime createdAt) {}
}