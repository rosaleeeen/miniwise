package com.rosaleens.miniwise.transfer.adapter.outbound.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public AccountRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int debitIfSufficientFunds(UUID senderAccountId, long amountMinor){
        String debitSenderBalance = "UPDATE accounts " +
                "SET bal_minor = bal_minor - :amountMinor " +
                "WHERE bal_minor >= :amountMinor AND id = :senderAccountId";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("amountMinor", amountMinor)
                .addValue("senderAccountId", senderAccountId);

        return jdbcTemplate.update(debitSenderBalance, params);
    }

    public int credit(UUID receiverAccountId, long amountMinor){
        String creditReceiverBalance = "UPDATE accounts " +
                "SET bal_minor = bal_minor + :amountMinor " +
                "WHERE id = :receiverAccountId";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("amountMinor", amountMinor)
                .addValue("receiverAccountId", receiverAccountId);

        return jdbcTemplate.update(creditReceiverBalance, params);
    }

    public long retrieveBalance(UUID accountId){
        String retrieveBalance = "SELECT bal_minor FROM accounts WHERE id = :accountId";

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("accountId", accountId);

        return jdbcTemplate.queryForObject(retrieveBalance, params, Long.class);
    }

    public enum AccountKind {
        USER,
        INTERNAL,
        FEES
    }
}
