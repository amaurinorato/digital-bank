package br.com.renner.digitalbank.api.dto;
import br.com.renner.digitalbank.domain.Account;
import java.math.BigDecimal;
public record AccountResponse(Long id, String name, BigDecimal balance) { public static AccountResponse from(Account a) { return new AccountResponse(a.getId(), a.getName(), a.getBalance()); } }
