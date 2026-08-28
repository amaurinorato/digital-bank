package br.com.renner.digitalbank.service;

import br.com.renner.digitalbank.domain.event.TransferCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TransferNotificationListener {

    private final NotificationService notifications;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifyRecipient(TransferCompletedEvent event) {
        notifications.notifyTransferReceived(
                event.destinationAccountId(), event.destinationAccountName(), event.amount(), event.sourceAccountId());
    }
}
