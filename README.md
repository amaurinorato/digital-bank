# Digital Bank API

Solução do teste técnico: uma API REST de banco digital para criar contas, transferir valores e consultar movimentações.

## Requisitos

- Java 17
- Maven 3.9+

## Como executar

```bash
mvn spring-boot:run
```

Com a aplicação em execução:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Console H2: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:digitalbank`
  - usuário: `sa`
  - senha: vazia

Ao iniciar, a API já disponibiliza três contas para demonstração: Ana Silva (R$ 1.000,00), Bruno Costa (R$ 750,00) e Carla Souza (R$ 250,00). Cada saldo inicial também fica registrado como uma movimentação de crédito.

Para rodar os testes:

```bash
mvn test
```

## Endpoints

| Método | Endpoint | Finalidade |
| --- | --- | --- |
| `POST` | `/api/accounts` | Cria uma conta com nome e saldo inicial. |
| `GET` | `/api/accounts/{id}` | Consulta saldo e dados da conta. |
| `GET` | `/api/transactions?accountId={id}` | Lista créditos e débitos da conta. |
| `POST` | `/api/transactions` | Realiza uma transferência entre duas contas. |

Exemplo de criação de conta:

```json
{ "name": "Ana", "initialBalance": 100.00 }
```

Exemplo de transferência:

```json
{ "sourceAccountId": 1, "destinationAccountId": 2, "amount": 25.50 }
```

## Decisões de arquitetura

- **Camadas:** controllers recebem HTTP/validação, `AccountService` concentra regras de negócio e transações, e repositórios isolam JPA/H2.
- **Dinheiro:** `BigDecimal` com precisão de duas casas, evitando imprecisão de ponto flutuante.
- **Consistência e concorrência:** a transferência é uma transação única; as duas contas são bloqueadas com `PESSIMISTIC_WRITE` em ordem crescente de ID, evitando perda de atualização e reduzindo risco de deadlock em transferências cruzadas.
- **Auditoria:** cada transferência produz um débito e um crédito persistidos como movimentações. Saldo inicial positivo também é registrado.
- **Dados iniciais:** `InitialDataConfig` cria uma base de três clientes somente quando o banco estiver vazio; assim a carga é segura para reinicializações em bancos persistentes.
- **Notificação:** a transferência publica um evento de conclusão; `TransferNotificationListener` processa a notificação somente após o commit do banco. A interface `NotificationService` permite substituir o log por e-mail, fila ou push sem alterar a regra de transferência.
- **Erros:** recurso inexistente retorna `404`; regra de negócio, como saldo insuficiente, retorna `422`; payload inválido retorna `400`.
- **Documentação:** OpenAPI/Swagger é disponibilizado por `springdoc-openapi`.

## Persistência

H2 em memória foi escolhido porque o enunciado deixa o banco livre
