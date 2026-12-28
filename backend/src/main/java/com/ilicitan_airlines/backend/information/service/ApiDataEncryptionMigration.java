package com.ilicitan_airlines.backend.information.service;

import com.ilicitan_airlines.backend.identify.service.PassengerDocumentCryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import java.util.Locale;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ApiDataEncryptionMigration implements ApplicationRunner {
    private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());
    private final JdbcTemplate jdbcTemplate;
    private final PassengerDocumentCryptoService cryptoService;
    private final PlatformTransactionManager transactionManager;

    @Override
    public void run(ApplicationArguments arguments) {
        Integer legacyColumn = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = 'api_data' AND column_name = 'document_number'
                """, Integer.class);
        if (legacyColumn == null || legacyColumn == 0) return;
        var transaction = new TransactionTemplate(transactionManager);
        int migrated;
        do {
            migrated = transaction.execute(_ -> {
                var items = jdbcTemplate.query("""
                        SELECT id, ticket_id, document_number, issuing_country, nationality_country
                        FROM api_data WHERE document_number IS NOT NULL ORDER BY id LIMIT 100 FOR UPDATE
                        """, (row, index) -> new LegacyDocument(row.getLong(1), row.getLong(2), row.getString(3), row.getString(4), row.getString(5)));
                for (var item : items) {
                    jdbcTemplate.update("""
                            UPDATE api_data SET document_number_encrypted = ?, document_number = NULL,
                            issuing_country = ?, nationality_country = ? WHERE id = ?
                            """, cryptoService.encryptApiDocument(item.number(), item.ticketId()), countryCode(item.issuingCountry()),
                            countryCode(item.nationalityCountry()), item.id());
                }
                return items.size();
            });
        } while (migrated > 0);
        Integer remaining = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM api_data WHERE document_number_encrypted IS NULL", Integer.class);
        if (remaining != null && remaining > 0) throw new IllegalStateException("Existen documentos API pendientes de cifrado");
    }

    private static String countryCode(String value) {
        if (COUNTRIES.contains(value)) return value;
        return COUNTRIES.stream().filter(code -> Locale.of("", code).getDisplayCountry(Locale.ENGLISH).equalsIgnoreCase(value))
                .findFirst().orElseThrow(() -> new IllegalStateException("Existe un país API legado sin código ISO válido"));
    }

    private record LegacyDocument(Long id, Long ticketId, String number, String issuingCountry, String nationalityCountry) {}
}
