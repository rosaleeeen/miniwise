package com.rosaleens.miniwise.transfer.adapter.outbound.persistence;

import com.rosaleens.miniwise.api.dto.ExistingTransaction;
import com.rosaleens.miniwise.api.dto.TransferResult;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Repository
public class TransactionRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public TransactionRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int insertNewTransaction(UUID id, UUID idemKey, String status, String kind) {
        String insertNewTransaction =
                "INSERT INTO transactions (id, idem_key, txn_status, kind, txn_at) " +
                        "VALUES (:txnId, :idemKey, :status, :kind, now())";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("txnId", id)
                .addValue("idemKey", idemKey)
                .addValue("status", status)
                .addValue("kind", kind);

        return jdbcTemplate.update(insertNewTransaction, params);
    }

    public ExistingTransaction loadPrevTransaction(UUID idemKey) {
        String selectPrevTransaction = "SELECT id, txn_status " +
                "FROM transactions WHERE idem_key = :idemKey";

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("idemKey", idemKey);

        return jdbcTemplate.queryForObject(
                selectPrevTransaction,
                params,
                new ExistingTransactionRowMapper()
        );
    }

    public int updatePostedTransactionStatus(UUID txnId) {
        String updatePostedStatus = "UPDATE transactions " +
                "SET txn_status = 'POSTED' WHERE id = :txnId AND txn_status = 'PENDING'";

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("txnId", txnId);

        return jdbcTemplate.update(updatePostedStatus, params);
    }

    public TransferResult getTransferResultByTransactionId(UUID txnId) {
        String getFieldsById = "SELECT txn.id AS txn_id, txn.txn_status, td.amount_minor " +
                "FROM transactions txn JOIN transfer_details td ON txn.id = td.txn_id " +
                "WHERE txn.id = :txnId";

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("txnId", txnId);

        return jdbcTemplate.queryForObject(
                getFieldsById,
                params,
                new TransferDetailsRepository.TransferResultRowMapper()
        );
    }

    public static class ExistingTransactionRowMapper implements RowMapper<ExistingTransaction> {

        @Override
        public ExistingTransaction mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new ExistingTransaction(
                    rs.getObject("id", UUID.class),
                    TransactionStatus.valueOf(rs.getString("txn_status"))
            );
        }
    }

    public enum TransactionKind {
        TRANSFER,
        FEE
    }

    public enum TransactionStatus {
        PENDING,
        POSTED,
        REVERSED
    }
}
