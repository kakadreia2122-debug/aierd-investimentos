# Aierd Investimentos - E-commerce Completo

Projeto e-commerce completo com Java (Spring Boot), HTML/CSS/JS, arquitetura MVC e banco MySQL.

## Stack
- Frontend: HTML5, CSS3, JavaScript
- Backend: Java 17 + Spring Boot (MVC)
- Banco: MySQL

## Estrutura
- `src/main/java` -> backend (controllers, services, models, repos)
- `src/main/resources/templates` -> páginas HTML (Thymeleaf)
- `src/main/resources/static` -> CSS/JS/imagens
- `db/` -> scripts SQL de criação e seed

## Como rodar
1. Crie o banco:
```
CREATE DATABASE aierd_ecommerce CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
2. Configure o acesso no `src/main/resources/application.properties`:
- `spring.datasource.username`
- `spring.datasource.password`

3. (Opcional e recomendado) Defina o ADMIN inicial via variáveis de ambiente:
```
$env:ADMIN_BOOTSTRAP_EMAIL = "admin@aierd.com"
$env:ADMIN_BOOTSTRAP_PASSWORD = "Admin123!"
$env:ADMIN_BOOTSTRAP_NAME = "Admin Aierd"
```
Na primeira execução, se não existir admin, o sistema criará automaticamente esse usuário com senha criptografada.

4. Rode o projeto:
```
mvn spring-boot:run
```

Acesse:
- Site: `http://localhost:8080`
- Admin: `http://localhost:8080/admin`

## Scripts SQL
- `db/schema.sql` -> criação das tabelas
- `db/seed.sql` -> dados iniciais (categorias e produtos)

Os scripts também são carregados automaticamente pela aplicação via `src/main/resources/db/`.

## Pagamentos
Estrutura pronta para PIX, Cartão e Boleto com prazo de expiração configurável em `application.properties`:
- `app.payment.expiration-minutes=30`

## Segurança
- Senhas criptografadas com BCrypt.
- Área admin protegida por sessão.

## Próximos passos sugeridos
- Integrar gateway de pagamento (Mercado Pago, Stripe, PagSeguro).
- Envio de e-mails transacionais.
- Deploy em ambiente cloud.
