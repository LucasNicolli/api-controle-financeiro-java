# API de Controle Financeiro

API REST para controle financeiro pessoal, desenvolvida em **Java 17** com **Spring Boot 3** e **PostgreSQL**.

## Funcionalidades

- Cadastro, edição, exclusão e consulta de transações (receitas e despesas)
- Filtro por tipo, categoria e período
- Resumo mensal com total de receitas, total de despesas e saldo
- Validação dos dados de entrada com mensagens de erro claras
- Testes unitários da camada de serviço

## Tecnologias

- Java 17
- Spring Boot 3 (Web, Data JPA, Validation)
- PostgreSQL
- Docker Compose
- JUnit 5 + Mockito

## Como executar

1. Suba o banco de dados:

```bash
docker compose up -d
```

2. Execute a aplicação:

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Endpoints principais

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/transacoes` | Cadastra uma transação |
| GET | `/transacoes` | Lista transações (filtros: `tipo`, `categoria`, `inicio`, `fim`) |
| GET | `/transacoes/{id}` | Busca uma transação |
| PUT | `/transacoes/{id}` | Atualiza uma transação |
| DELETE | `/transacoes/{id}` | Remove uma transação |
| GET | `/transacoes/resumo?ano=2026&mes=12` | Resumo financeiro do mês |

## Exemplo de cadastro

```json
{
  "descricao": "Salário",
  "valor": 5462.00,
  "tipo": "RECEITA",
  "categoria": "Trabalho",
  "data": "2026-12-05"
}
```

## Autor

Lucas Nicoli dos Santos — desenvolvedor Java em transição de carreira, engenheiro eletricista e de controle e automação.
