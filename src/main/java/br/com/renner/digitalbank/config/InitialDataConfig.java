package br.com.renner.digitalbank.config;

import br.com.renner.digitalbank.api.dto.CreateAccountRequest;
import br.com.renner.digitalbank.repository.AccountRepository;
import br.com.renner.digitalbank.service.AccountService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class InitialDataConfig {
    @Bean
    ApplicationRunner loadInitialAccounts(AccountRepository accounts, AccountService accountService) {
        return args -> {
            if (accounts.count() != 0) return;
            accountService.create(new CreateAccountRequest("Ana Silva", new BigDecimal("1000.00")));
            accountService.create(new CreateAccountRequest("Bruno Costa", new BigDecimal("750.00")));
            accountService.create(new CreateAccountRequest("Carla Souza", new BigDecimal("250.00")));
        };
    }
}
