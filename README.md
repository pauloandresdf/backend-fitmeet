# XP API - Bootcamp Fullstack

Este projeto é uma API REST desenvolvida em Spring Boot para o gerenciamento de atividades físicas/sociais, incluindo um sistema de gamificação com XP, Níveis e Conquistas.

## Tecnologias Utilizadas
- **Java 25**
- **Spring Boot 4.0.6**
- **PostgreSQL** (Banco de dados)
- **LocalStack** (Simulação de S3 para upload de avatar)
- **Liquibase** (Migrações de banco de dados)
- **JWT** (Segurança e Autenticação)
- **Docker & Docker Compose**

## Como Executar

### Pré-requisitos
- Docker e Docker Compose instalados.

### Passo a Passo

1. **Clonar o repositório**
2. **Subir os serviços via Docker Compose**
   ```bash
   docker-compose up --build
   ```
   Isso iniciará:
   - O Banco de Dados na porta `5433`.
   - O LocalStack (S3) na porta `4566`.
   - A API na porta `8080`.

3. **Acessar a Documentação (Swagger)**
   Abra o navegador em: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

4. **Autenticação**
   - Utilize o endpoint `/auth/register` para criar um usuário.
   - Utilize `/auth/sign-in` para obter o token JWT.
   - Clique no botão **Authorize** no topo do Swagger e insira o token (formato: `Bearer <token>`).

## Estrutura do Projeto
- `backend/`: Código fonte da aplicação Spring Boot.
- `docker-compose.yml`: Configuração da infraestrutura local.

## Testes
Para rodar os testes unitários:
```bash
cd backend
./gradlew test
```

## Validações Implementadas (E1 - E19)
A API cobre rigorosamente todas as validações de negócio exigidas, incluindo:
- Unicidade de CPF e E-mail.
- Imutabilidade de CPF.
- Bloqueio de usuários desativados (Soft Delete).
- Validação de formato de imagem (PNG/JPG).
- Regras de participação e check-in em atividades.
