package br.com.renner.digitalbank.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CreateAccountRequest(@NotBlank(message = "O nome é obrigatório") @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres") String name,
                                   @NotNull(message = "O saldo inicial é obrigatório") @DecimalMin(value = "0.00", message = "O saldo inicial não pode ser negativo")
                                   @Digits(integer = 17, fraction = 2, message = "O saldo inicial deve ter no máximo duas casas decimais") BigDecimal initialBalance) { }
