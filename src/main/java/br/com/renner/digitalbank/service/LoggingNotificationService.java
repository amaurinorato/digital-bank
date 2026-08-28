package br.com.renner.digitalbank.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class LoggingNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationService.class);

    @Override public void notifyTransferReceived(Long recipientAccountId, String recipientName, BigDecimal amount, Long sourceAccountId) {
        log.info("Notificação: conta {} ({}) recebeu {} da conta {}", recipientAccountId, recipientName, amount, sourceAccountId);
    }
}
