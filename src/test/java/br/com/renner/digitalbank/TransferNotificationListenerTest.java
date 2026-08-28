package br.com.renner.digitalbank;

import br.com.renner.digitalbank.domain.event.TransferCompletedEvent;
import br.com.renner.digitalbank.service.NotificationService;
import br.com.renner.digitalbank.service.TransferNotificationListener;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.mockito.Mockito.*;

class TransferNotificationListenerTest {
    @Test
    void notifiesRecipientFromCompletedTransferEvent() {
        NotificationService notifications = mock(NotificationService.class);
        TransferNotificationListener listener = new TransferNotificationListener(notifications);
        TransferCompletedEvent event = new TransferCompletedEvent(1L, 2L, "Bruno", new BigDecimal("35.00"), Instant.now());

        listener.notifyRecipient(event);

        verify(notifications).notifyTransferReceived(2L, "Bruno", new BigDecimal("35.00"), 1L);
    }
}
