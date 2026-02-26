package com.rosaleens.miniwise.transfer.adapter.outbound.persistence;

import com.rosaleens.miniwise.api.dto.LedgerEntry;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@Repository
public class EntryRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public EntryRepository(NamedParameterJdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addLedgerEntry (UUID ledgerId, UUID accountId, UUID transactionId, long amountMinor) {
        String insertNewEntry = "INSERT INTO entries (id, acct_id, txn_id, amount_minor) " +
                "VALUES (:ledgerId, :accountId, :transactionId, :amountMinor)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ledgerId", ledgerId)
                .addValue("accountId", accountId)
                .addValue("transactionId", transactionId)
                .addValue("amountMinor", amountMinor);

        jdbcTemplate.update(insertNewEntry, params);
    }

    public List<LedgerEntry> retrieveAccountLedger(UUID accountId) {
        String retrieveAccountEntries = "SELECT e.id AS entry_id, t.id AS txn_id, amount_minor, txn_at " +
                "FROM entries e JOIN transactions t ON e.txn_id = t.id " +
                "WHERE e.acct_id = :accountId AND t.txn_status = 'POSTED' " +
                "ORDER BY txn_at DESC";

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("accountId", accountId);

        return jdbcTemplate.query(
                retrieveAccountEntries,
                params,
                new LedgerEntryRowMapper()
        );
    }

    public static class LedgerEntryRowMapper implements RowMapper<LedgerEntry> {
        @Override
        public @Nullable LedgerEntry mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp ts = rs.getTimestamp("txn_at");

            return new LedgerEntry(
                    rs.getObject("entry_id", UUID.class),
                    rs.getObject("txn_id", UUID.class),
                    rs.getObject("amount_minor", Long.class),
                    ts.toInstant()
            );
        }
    }
}
