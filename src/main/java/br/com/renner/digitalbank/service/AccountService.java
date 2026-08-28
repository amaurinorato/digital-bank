package br.com.renner.digitalbank.service;

import br.com.renner.digitalbank.api.dto.AccountResponse;
import br.com.renner.digitalbank.api.dto.CreateAccountRequest;
import br.com.renner.digitalbank.domain.*;
import br.com.renner.digitalbank.exception.NotFoundException;
import br.com.renner.digitalbank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        Account account = accounts.save(new Account(request.name().trim(), request.initialBalance()));
        if (request.initialBalance().signum() > 0)
            transactions.save(new Transaction(account, TransactionType.CREDIT, request.initialBalance(), "Saldo inicial"));
        return AccountResponse.from(account);
    }
    @Transactional(readOnly = true)
    public AccountResponse get(Long id) { return AccountResponse.from(find(id)); }
    private Account find(Long id) { return accounts.findById(id).orElseThrow(() -> new NotFoundException("Conta " + id + " não encontrada")); }
}
