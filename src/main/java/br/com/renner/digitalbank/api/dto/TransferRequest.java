package br.com.renner.digitalbank.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record TransferRequest(
        @NotNull(message = "O ID da conta de origem é obrigatório")
        @Positive(message = "O ID da conta de origem deve ser maior que zero") Long sourceAccountId,
        @NotNull(message = "O ID da conta de destino é obrigatório")
        @Positive(message = "O ID da conta de destino deve ser maior que zero") Long destinationAccountId,
        @NotNull(message = "O valor da transferência é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor da transferência deve ser de pelo menos 0,01")
        @Digits(integer = 17, fraction = 2, message = "O valor da transferência deve ter no máximo duas casas decimais") BigDecimal amount) { }
