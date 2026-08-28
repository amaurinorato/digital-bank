package br.com.renner.digitalbank.api;

import br.com.renner.digitalbank.api.dto.TransactionResponse;
import br.com.renner.digitalbank.api.dto.TransferRequest;
import br.com.renner.digitalbank.api.dto.TransferResponse;
import br.com.renner.digitalbank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping("/transactions") @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Realiza uma transferência entre contas")
    public TransferResponse create(@Valid @RequestBody TransferRequest request) {
        return service.transfer(request);
    }

    @GetMapping("/transactions") @Operation(summary = "Lista as movimentações de uma conta")
    public List<TransactionResponse> listByAccount(@RequestParam Long accountId) {
        return service.listByAccount(accountId);
    }
}
