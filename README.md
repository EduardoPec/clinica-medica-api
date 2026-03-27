# Clínica Médica API

API REST desenvolvida com **Spring Boot** para gerenciamento de uma clínica médica, permitindo o controle de médicos, pacientes e consultas, com autenticação via **JWT** e validações robustas de regras de negócio.

---

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security (JWT)
- Hibernate
- Flyway (migrações de banco)
- PostgreSQL
- Bean Validation (Jakarta Validation)
- Swagger / OpenAPI
- JUnit + MockMvc (testes)
- Docker + Docker Compose 

---

## Funcionalidades

### Médicos
- Cadastro de médicos
- Listagem paginada
- Atualização de dados
- Exclusão lógica (inativação)
- Detalhamento por ID

### Pacientes
- Cadastro de pacientes
- Listagem paginada
- Atualização de dados
- Exclusão lógica (inativação)
- Detalhamento por ID

### Consultas
- Agendamento de consultas
- Cancelamento de consultas

### Autenticação
- Login com usuário e senha
- Geração de token JWT
- Proteção de endpoints com Spring Security

---

## Regras de negócio implementadas

### Agendamento de consulta

- Deve ser feito com **mínimo de 30 minutos de antecedência**
- Deve estar dentro do horário de funcionamento:
  - 🕖 07:00 às 18:00
  - ❌ Não funciona aos domingos
- Médico e paciente devem estar **ativos**
- O médico **não pode ter outra consulta no mesmo horário**
- O paciente **não pode ter mais de uma consulta no mesmo dia**

### ❌ Cancelamento de consulta

- Só pode ser feito com **mínimo de 24h de antecedência**
- Deve informar um **motivo de cancelamento**

---

## Segurança

A API utiliza **JWT (JSON Web Token)** para autenticação.

### Fluxo:
1. Fazer login em `/login`
2. Receber token JWT
3. Enviar no header das requisições:

```http
Authorization: Bearer SEU_TOKEN
```

### Regras:
- Endpoints protegidos exigem autenticação
- Exclusão de médicos e pacientes exige role `ADMIN`

---

## Estrutura do projeto
```
src/main/java/clinica/med/api
│
├── controller      # Endpoints REST
├── service         # Regras de negócio
├── repository      # Acesso ao banco de dados
├── model           # Entidades do sistema
│   ├── dto         # DTOs (request/response)
│   └── enums       # Enumerações
├── validations     # Validações de regras de negócio
│   ├── agendamento
│   └── cancelamento
├── security        # Configuração JWT e autenticação
│   └── dto 
├── config          # Configurações gerais (Security, Swagger)
└── exceptions      # Tratamento global de erros
```

---

## Testes

A aplicação possui testes automatizados utilizando:

- JUnit
- MockMvc
- Testes de repository
- Testes de controller

---

## Documentação da API

Disponível via Swagger:
```
http://localhost:8080/swagger-ui.html
```
ou
```
http://localhost:8080/swagger-ui/index.html
```

---

## Docker & Containerização

A aplicação foi totalmente containerizada utilizando **Docker Compose**, com:

- PostgreSQL
- API Spring Boot
- Rede isolada
- Volume persistente

### Estrutura Docker
- Dockerfile
- docker-compose.yml
- .env.example

---

## Configuração (docker-compose.yml)

Configuração dos serviços:

### Serviços:

PostgreSQL
- Porta: 5432
- Volume persistente
- Configuração via variáveis de ambiente

API (Spring Boot)
- Porta: 8080
- Conectada ao banco via network interna
- Flyway habilitado automaticamente

---

## Variáveis de ambiente
Crie um arquivo .env baseado no .env.example:
```
POSTGRES_DB=clinicamedica_api
DB_USER=postgres
DB_PASSWORD=senha
JWT_SECRET=seu_secret
```

---

## Como executar com Docker

### 🔹 Subir aplicação
```
docker-compose up --build
```

### 🔹 Rodar em background
```
docker-compose up -d
```

### 🔹 Parar aplicação
```
docker-compose down
```

### 🔹Resetar banco (remover volume)
```
docker-compose down -v
```

---

## Acessos
API:
```
http://localhost:8080
```
Swagger:
```
http://localhost:8080/swagger-ui/index.html
```

---

## Configuração de ambientes

A aplicação possui suporte a múltiplos profiles:

### 🔹 Desenvolvimento (application.yaml)

Configuração padrão:

- Banco local PostgreSQL
- SQL exibido no console
- JWT com secret configurável

---

### 🔹 Produção (application-prod.yaml)

- Configuração via variáveis de ambiente
- SQL desativado

---

### 🔹 Teste (application-test.yaml)

- Banco isolado para testes

---

## Variáveis de ambiente

Para rodar em produção:
```
DB_URL=jdbc:postgresql://localhost:5432/clinica
DB_USERNAME=usuario
DB_PASSWORD=senha
JWT_SECRET=seu_secret
```

---


## Como executar o projeto local (Sem Docker)

🔹 Pré-requisitos
- Java 21+
- Maven
- PostgreSQL

🔹 Rodar localmente
```
mvn spring-boot:run
```

🔹 Rodar com profile específico
```
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

---


## Migrações

Gerenciadas via Flyway:
```
src/main/resources/db/migration
```

---


## Boas práticas aplicadas

- Arquitetura em camadas
- DTOs para entrada e saída
- Validações desacopladas (Strategy Pattern)
- Tratamento global de exceções
- Segurança stateless com JWT
- Paginação com Spring Data
- Profiles por ambiente
- Código limpo e organizado

---

## Autor

- GitHub: https://github.com/EduardoPec
- LinkedIn: https://www.linkedin.com/in/eduardopecanhasantos/

---

## Status

### Melhorias futuras

- CI/CD
- Logs estruturados
- Refresh Token
- Testes de integração
- Deploy em nuvem
