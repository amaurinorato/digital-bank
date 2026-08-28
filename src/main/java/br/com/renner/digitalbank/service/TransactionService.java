package br.com.renner.digitalbank.service;

import br.com.renner.digitalbank.api.dto.TransactionResponse;
import br.com.renner.digitalbank.api.dto.TransferRequest;
import br.com.renner.digitalbank.api.dto.TransferResponse;
import br.com.renner.digitalbank.domain.*;
import br.com.renner.digitalbank.domain.event.TransferCompletedEvent;
import br.com.renner.digitalbank.exception.BusinessException;
import br.com.renner.digitalbank.exception.NotFoundException;
import br.com.renner.digitalbank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<TransactionResponse> listByAccount(Long accountId) {
        if (!accounts.existsById(accountId)) throw new NotFoundException("Conta " + accountId + " não encontrada");
        return transactions.findByAccountIdOrderByOccurredAtDesc(accountId).stream().map(TransactionResponse::from).toList();
    }

    /**
     * Transfers funds between two distinct accounts as a single atomic transaction.
     * <p>
     * Both accounts are acquired with pessimistic write locks in ascending ID order. This
     * prevents concurrent updates from producing an inconsistent balance and avoids deadlocks
     * when two transfers involve the same pair of accounts in opposite directions. Once the
     * locks are held, the method validates the source balance, updates both balances, and records
     * the matching debit and credit entries. Finally, it publishes a completion event; the
     * associated notification is delivered only after the database transaction commits.
     *
     * @param request source account, destination account, and amount to transfer
     * @return the completed transfer details
     * @throws BusinessException if both account IDs are equal or the source balance is insufficient
     * @throws NotFoundException if either account does not exist
     */
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        validateDifferentAccounts(request);
        LockedAccounts lockedAccounts = lockAccounts(request);
        validateSufficientBalance(lockedAccounts.source(), request.amount());
        updateBalances(lockedAccounts, request.amount());
        recordTransactions(lockedAccounts, request.amount());

        Instant completedAt = Instant.now();
        publishTransferCompletedEvent(lockedAccounts, request.amount(), completedAt);
        return new TransferResponse(lockedAccounts.source().getId(), lockedAccounts.destination().getId(), request.amount(), completedAt);
    }

    private void validateDifferentAccounts(TransferRequest request) {
        if (request.sourceAccountId().equals(request.destinationAccountId())) {
            throw new BusinessException("A conta de origem deve ser diferente da conta de destino");
        }
    }

    private LockedAccounts lockAccounts(TransferRequest request) {
        Long firstId = Math.min(request.sourceAccountId(), request.destinationAccountId());
        Long secondId = Math.max(request.sourceAccountId(), request.destinationAccountId());
        Account first = findForUpdate(firstId);
        Account second = findForUpdate(secondId);
        Account source = request.sourceAccountId().equals(firstId) ? first : second;
        Account destination = request.destinationAccountId().equals(firstId) ? first : second;
        return new LockedAccounts(source, destination);
    }

    private void validateSufficientBalance(Account source, java.math.BigDecimal amount) {
        if (source.getBalance().compareTo(amount) < 0) throw new BusinessException("Saldo insuficiente");
    }

    private void updateBalances(LockedAccounts accounts, java.math.BigDecimal amount) {
        accounts.source().debit(amount);
        accounts.destination().credit(amount);
    }

    private void recordTransactions(LockedAccounts accounts, java.math.BigDecimal amount) {
        Account source = accounts.source();
        Account destination = accounts.destination();
        transactions.save(new Transaction(source, TransactionType.DEBIT, amount, "Transferência para conta " + destination.getId()));
        transactions.save(new Transaction(destination, TransactionType.CREDIT, amount, "Transferência recebida da conta " + source.getId()));
    }

    private void publishTransferCompletedEvent(LockedAccounts accounts, java.math.BigDecimal amount, Instant completedAt) {
        Account source = accounts.source();
        Account destination = accounts.destination();
        eventPublisher.publishEvent(new TransferCompletedEvent(source.getId(), destination.getId(), destination.getName(), amount, completedAt));
    }

    private Account findForUpdate(Long id) { return accounts.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Conta " + id + " não encontrada")); }
    private record LockedAccounts(Account source, Account destination) { }
}
