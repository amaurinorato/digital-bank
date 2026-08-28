package br.com.renner.digitalbank.service;

import java.math.BigDecimal;

public interface NotificationService {
    void notifyTransferReceived(Long recipientAccountId, String recipientName, BigDecimal amount, Long sourceAccountId);
}
