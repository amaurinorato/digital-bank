package br.com.renner.digitalbank.api;

import br.com.renner.digitalbank.api.dto.AccountResponse;
import br.com.renner.digitalbank.api.dto.CreateAccountRequest;
import br.com.renner.digitalbank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService service;

    @PostMapping("/accounts") @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Cria uma conta")
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest request) {
        return service.create(request);
    }

    @GetMapping("/accounts/{id}") @Operation(summary = "Consulta uma conta")
    public AccountResponse get(@PathVariable Long id) {
        return service.get(id);
    }

}
