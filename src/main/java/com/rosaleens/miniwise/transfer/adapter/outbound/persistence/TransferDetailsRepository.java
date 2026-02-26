package com.rosaleens.miniwise.transfer.adapter.outbound.persistence;

import com.rosaleens.miniwise.api.dto.TransferDetails;
import com.rosaleens.miniwise.api.dto.TransferResult;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Repository
public class TransferDetailsRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public TransferDetailsRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public TransferDetails loadPrevTransactionDetails(UUID idemKey){
        String loadTransactionDetails = "SELECT * FROM transfer_details WHERE idem_key = :idemKey";

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("idemKey", idemKey);

        return jdbcTemplate.queryForObject(
                loadTransactionDetails,
                params,
                new TransferDetailsRowMapper()
        );
    }

    public int insertNewTransferDetails(UUID txnId, UUID senderAccountId, UUID receiverAccountId, long amountMinor) {
        String insertNewTransaction = "INSERT INTO transfer_details " +
                "VALUES (:txnId, :senderAccountId, :receiverAccountId, :amountMinor)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("txnId", txnId)
                .addValue("senderAccountId", senderAccountId)
                .addValue("receiverAccountId", receiverAccountId)
                .addValue("amountMinor", amountMinor);

        return jdbcTemplate.update(insertNewTransaction, params);
    }

    public static class TransferDetailsRowMapper implements RowMapper<TransferDetails> {

        @Override
        public TransferDetails mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new TransferDetails (
                    rs.getObject("txn_id", UUID.class),
                    rs.getObject("sender_acct_id", UUID.class),
                    rs.getObject("receiver_acct_id", UUID.class),
                    rs.getObject("amount_minor", Long.class)
            );
        }
    }

    public static class TransferResultRowMapper implements RowMapper<TransferResult> {

        @Override
        public TransferResult mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new TransferResult(
                    rs.getObject("txn_id", UUID.class),
                    TransactionRepository.TransactionStatus.valueOf(rs.getString("txn_status")),
                    rs.getLong("amount_minor")
            );
        }
    }
}
