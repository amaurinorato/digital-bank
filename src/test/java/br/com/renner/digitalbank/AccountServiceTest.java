package br.com.renner.digitalbank;

import br.com.renner.digitalbank.api.dto.TransferRequest;
import br.com.renner.digitalbank.domain.Account;
import br.com.renner.digitalbank.domain.event.TransferCompletedEvent;
import br.com.renner.digitalbank.repository.AccountRepository;
import br.com.renner.digitalbank.repository.TransactionRepository;
import br.com.renner.digitalbank.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    @Test
    void transfersFundsAndPublishesCompletionEvent() throws Exception {
        AccountRepository accounts = mock(AccountRepository.class);
        TransactionRepository transactions = mock(TransactionRepository.class);
        ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
        Account source = account(1L, "Ana", "100.00");
        Account destination = account(2L, "Bruno", "10.00");
        when(accounts.findByIdForUpdate(1L)).thenReturn(Optional.of(source));
        when(accounts.findByIdForUpdate(2L)).thenReturn(Optional.of(destination));
        TransactionService service = new TransactionService(accounts, transactions, eventPublisher);

        service.transfer(new TransferRequest(1L, 2L, new BigDecimal("35.00")));

        assertThat(source.getBalance()).isEqualByComparingTo("65.00");
        assertThat(destination.getBalance()).isEqualByComparingTo("45.00");
        verify(transactions, times(2)).save(any());
        var event = org.mockito.ArgumentCaptor.forClass(TransferCompletedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertThat(event.getValue().destinationAccountId()).isEqualTo(2L);
        assertThat(event.getValue().amount()).isEqualByComparingTo("35.00");
    }

    private Account account(Long id, String name, String balance) throws Exception {
        Account account = new Account(name, new BigDecimal(balance));
        Field field = Account.class.getDeclaredField("id"); field.setAccessible(true); field.set(account, id);
        return account;
    }
}
