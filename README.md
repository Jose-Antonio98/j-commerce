# J-Commerce

API REST de e-commerce construída com Java, Spring Boot, PostgreSQL e Flyway.

## Requisitos

- JDK 26
- Docker Desktop com Docker Compose
- PowerShell no Windows

## Executar localmente

1. Copie `.env.example` para `.env` e configure `POSTGRES_PASSWORD` e `JWT_SECRET_BASE64`. O Spring Boot carrega esse arquivo ao iniciar a partir da raiz do projeto; variáveis definidas no ambiente do sistema têm precedência. A chave JWT deve ser Base64 e representar pelo menos 32 bytes. No PowerShell, gere uma chave com:

   ```powershell
   $key = New-Object byte[] 32
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($key)
   [Convert]::ToBase64String($key)
   ```

2. Inicie o PostgreSQL:

   ```powershell
   docker compose up -d postgres
   ```

3. Inicie a API pelo IntelliJ ou execute:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

O Spring Boot aplica as migrations Flyway ao iniciar. O Compose inicia somente o PostgreSQL; a API roda separadamente na porta `8081`, conectando ao banco pela porta `5433`. A documentação OpenAPI fica disponível em `http://localhost:8081/swagger-ui/index.html`.

## Testes

```powershell
.\mvnw.cmd test
```

Os testes unitários e o teste básico de contexto usam H2. Os testes de integração iniciam um PostgreSQL descartável com Testcontainers para validar migrations, schema Hibernate e operações/autorização do carrinho; esses testes requerem Docker em execução.

Se o Docker Desktop no Windows não conseguir iniciar o container auxiliar Ryuk do Testcontainers, execute a suíte com `$env:TESTCONTAINERS_RYUK_DISABLED = "true"` antes de `.\mvnw.cmd test`. Isso desativa a limpeza automática de containers órfãos se o processo de testes for encerrado à força.

## Banco de dados e migrations

Os dados do PostgreSQL ficam no volume Docker `postgres_data` e sobrevivem a reinicializações do container. `docker compose down -v` apaga esse volume e todos os dados; não use esse comando como solução padrão para erros de migration.

Migrations já aplicadas são imutáveis. A V2 antiga promovia `user@example.com` a administrador para teste e foi aposentada; a V10 rebaixa esse usuário para cliente caso ele exista. Em bancos que já registraram a V2 ou uma versão anterior da V9, é necessário reconciliar o histórico Flyway uma vez após atualizar o código. Antes de executar `flyway repair`, faça backup e confirme que o schema existente corresponde às migrations atuais: `repair` ajusta apenas o histórico, não executa SQL nem corrige tabelas. Em caso de divergência de schema, preserve os dados e crie uma migration corretiva em vez de apagar o volume.

Para desenvolver, crie uma nova migration versionada em `src/main/resources/db/migration`; não edite versões que já foram aplicadas em um banco compartilhado.

Não há uma conta administrativa de teste criada automaticamente. O cadastro público sempre cria clientes; a promoção de uma conta para `ADMIN` deve ser feita por um operador autorizado, diretamente no banco e fora de migrations de teste.

Os access tokens identificam o usuário pelo UUID no claim padrão `sub`; tokens antigos que usavam o email como `sub` são rejeitados e o usuário precisa autenticar novamente.
