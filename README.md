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

A aplicação foi totalmente containerizada utilizando **Docker Compose**, com o PostgreSQL rodando localmente na máquina host.

### Estrutura Docker
- Dockerfile
- docker-compose.yml
- .env.example

---

## Configuração (docker-compose.yml)

A aplicação se conecta ao PostgreSQL local utilizando host.docker.internal:

```
version: '3.8'

services:
  app:
    build: .
    container_name: clinica_app
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://host.docker.internal:5432/${POSTGRES_DB:-clinicamedica_api}
      SPRING_DATASOURCE_USERNAME: ${DB_USER:-postgres}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
    networks:
      - clinica_network
    restart: unless-stopped
    extra_hosts:
      - "host.docker.internal:host-gateway"

networks:
  clinica_network:
    driver: bridge
```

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

## Pré-requisitos

### Para rodar com Docker:
- Docker e Docker Compose instalados
- PostgreSQL instalado e rodando localmente

### Para rodar localmente (sem Docker):
- Java 21+
- Maven
- PostgreSQL instalado e rodando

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

### 🔹 Acompanhar logs
```
docker-compose logs -f app
```

### 🔹 Parar aplicação
```
docker-compose down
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

### 🔹 Docker (application-docker.yaml)

- Configuração para rodar no container
- Conecta ao PostgreSQL local via host.docker.internal
- Flyway habilitado com baseline

---

### 🔹 Produção (application-prod.yaml)

- Configuração via variáveis de ambiente
- SQL desativado
- Flyway habilitado

---

### 🔹 Teste (application-test.yaml)

- Banco isolado para testes
- ddl-auto: create-drop
- Flyway desabilitado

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

### Migrações implementadas:


- V1__create-table-medicos.sql (Tabela de médicos)
- V2__alter-table-medicos-add-column-telefone.sql (Adiciona telefone)
- V3__create-table-pacientes.sql (Tabela de pacientes)
- V4__alter-table-medicos-add-column-ativo.sql (Controle de ativo)
- V5__alter-table-pacientes-add-column-ativo.sql (Controle de ativo)
- V6__create-table-usuarios.sql (Tabela de usuários)
- V7__create-table-consultas.sql (Tabela de consultas)
- V8__alter-table-consultas-add-column-motivo_cancelamento.sql (Motivo de cancelamento)
- V9__insert-usuario_padrao.sql (Usuário padrão)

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
- Monitoramento com Spring Actuator
