# 🚗 Locadora de Veículos — Spring Boot + MySQL

Sistema web simples para gerenciar uma locadora de veículos, com **CRUD completo**
(GET, POST, PUT, DELETE) de 5 entidades relacionadas entre si, demonstrando os
**4 tipos de relacionamento JPA**: `@OneToOne`, `@OneToMany`, `@ManyToOne` e `@ManyToMany`.

Trabalho acadêmico — Sistemas de Informação.

## Tecnologias

| Item | Versão |
|---|---|
| Java | 17 |
| Spring Boot | 3.3.5 (Web, Data JPA, Validation) |
| Banco de dados | MySQL 8 (driver `mysql-connector-j`) |
| Build | Maven |
| Front-end | HTML + CSS + JavaScript puro (`fetch`) |

---

## 1. Instalando o MySQL

### macOS (inclusive Catalina)
**Opção A — instalador oficial (mais simples):**
1. Baixe o **MySQL Community Server** em https://dev.mysql.com/downloads/mysql/
   - No Catalina (10.15), use a versão **8.0.x** (as versões 8.1+ exigem macOS mais novo).
     Em "Archives" (https://downloads.mysql.com/archives/community/) escolha 8.0.x e *macOS 10.15 (x86, 64-bit), DMG Archive*.
2. Durante a instalação, escolha **"Use Legacy Password Encryption"** (evita problemas de autenticação)
   e defina a senha do usuário `root` (ex.: `root`).
3. Inicie o servidor em *Preferências do Sistema → MySQL → Start MySQL Server*.

**Opção B — Homebrew:**
```bash
brew install mysql@8.0
```
```bash
brew services start mysql@8.0
```
```bash
$(brew --prefix mysql@8.0)/bin/mysql_secure_installation
```

### Windows / Linux
- Windows: instale pelo *MySQL Installer* (https://dev.mysql.com/downloads/installer/).
- Ubuntu/Debian: `sudo apt install mysql-server`.

### Testando a conexão
```bash
mysql -u root -p
```
> Não é preciso criar o banco: a URL de conexão usa `createDatabaseIfNotExist=true`,
> então o `locadora_db` é criado automaticamente na primeira execução.

---

## 2. Configurando usuário e senha do banco

Em `src/main/resources/application.properties`:
```properties
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}
```
Ou seja: se as variáveis de ambiente `DB_USER` e `DB_PASSWORD` existirem, elas são usadas;
senão, o padrão é **usuário `root` / senha `root`**.

Se a sua senha for diferente, defina as variáveis no terminal antes de rodar
(macOS/Linux):
```bash
export DB_USER=root
export DB_PASSWORD=minhaSenha
```
Windows (PowerShell):
```powershell
$env:DB_USER="root"; $env:DB_PASSWORD="minhaSenha"
```
No IntelliJ: *Run → Edit Configurations → Environment variables*.

---

## 3. Executando

Pré-requisitos: **JDK 17** e **Maven** instalados (`java -version` e `mvn -v`).

```bash
mvn spring-boot:run
```

Depois acesse:
- **Front-end:** http://localhost:8080
- **API:** http://localhost:8080/veiculos (por exemplo)

Na primeira execução, o `DataLoader` insere dados de exemplo
(3 categorias, 5 veículos, 4 acessórios e 3 clientes com CNH).
Nas próximas, ele detecta que já há dados e **não duplica** nada.

> Para recomeçar do zero: `DROP DATABASE locadora_db;` no MySQL e rode a aplicação de novo.

---

## 4. Estrutura do projeto

```
src/main/java/com/locadora
├── LocadoraApplication.java      # classe principal
├── model/                        # entidades JPA (tabelas)
├── repository/                   # interfaces JpaRepository (acesso ao banco)
├── service/                      # regras de negócio
├── controller/                   # endpoints REST (@RestController)
├── dto/                          # objetos de entrada (Request) e saída (Response)
├── exception/                    # exceções + handler global (@RestControllerAdvice)
└── config/DataLoader.java        # dados iniciais (CommandLineRunner)
src/main/resources
├── application.properties        # configuração do MySQL/JPA
└── static/index.html             # front-end
database/schema.sql               # script SQL das tabelas (documentação)
requests.http                     # exemplos de requisições (IntelliJ / VS Code)
locadora.postman_collection.json  # mesma coleção para o Postman
```

**Fluxo de uma requisição:** `Controller` → `Service` (regras) → `Repository` → MySQL.
As entidades nunca são devolvidas direto no JSON: o Service converte para **DTOs**
(`...Response`), o que evita a **recursão infinita** dos relacionamentos bidirecionais
(ex.: Categoria → Veículos → Categoria → ...).

---

## 5. Diagrama das entidades

```mermaid
erDiagram
    CLIENTE ||--o| CNH : "1:1 (@OneToOne)"
    CATEGORIA ||--o{ VEICULO : "1:N (@OneToMany) / N:1 (@ManyToOne)"
    VEICULO }o--o{ ACESSORIO : "N:N (@ManyToMany) via veiculo_acessorio"

    CLIENTE {
        bigint id PK
        varchar nome
        varchar cpf UK
        varchar email
        varchar telefone
    }
    CNH {
        bigint id PK
        varchar numero UK
        varchar categoria
        date data_validade
        bigint cliente_id FK "UNIQUE"
    }
    CATEGORIA {
        bigint id PK
        varchar nome UK
        varchar descricao
        decimal valor_diaria
    }
    VEICULO {
        bigint id PK
        varchar placa UK
        varchar modelo
        varchar marca
        int ano
        varchar cor
        bit disponivel
        bigint categoria_id FK
    }
    ACESSORIO {
        bigint id PK
        varchar nome UK
        decimal valor_adicional
    }
```

### Onde está cada relacionamento

| Tipo | Entidades | Onde no código | Lado dono (tem a FK) |
|---|---|---|---|
| **Um-para-Um** | Cliente ↔ Cnh | `Cliente.cnh` (`mappedBy`) e `Cnh.cliente` (`@JoinColumn`) | `Cnh` → coluna `cliente_id UNIQUE` |
| **Um-para-Muitos** | Categoria → Veículos | `Categoria.veiculos` (`@OneToMany(mappedBy)`) | — (lado inverso) |
| **Muitos-para-Um** | Veículos → Categoria | `Veiculo.categoria` (`@ManyToOne`) | `Veiculo` → coluna `categoria_id` |
| **Muitos-para-Muitos** | Veículo ↔ Acessório | `Veiculo.acessorios` (`@JoinTable`) e `Acessorio.veiculos` (`mappedBy`) | `Veiculo` → tabela `veiculo_acessorio` |

---

## 6. Endpoints

Todos os recursos seguem o mesmo padrão:

| Método | URL | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/recurso` | Lista todos | 200 | — |
| GET | `/recurso/{id}` | Busca por ID | 200 | 404 |
| POST | `/recurso` | Cria | 201 | 400 |
| PUT | `/recurso/{id}` | Atualiza | 200 | 400, 404 |
| DELETE | `/recurso/{id}` | Remove | 204 | 400, 404 |

Recursos: `/clientes`, `/cnhs`, `/categorias`, `/veiculos`, `/acessorios`.

**Endpoints extras (relacionamentos):**

| Método | URL | Descrição |
|---|---|---|
| GET | `/categorias/{id}/veiculos` | Veículos de uma categoria (1:N) → 200 |
| POST | `/veiculos/{id}/acessorios/{acessorioId}` | Vincula um acessório ao veículo (N:N) → 200 |
| DELETE | `/veiculos/{id}/acessorios/{acessorioId}` | Desvincula o acessório (N:N) → 204 |

### Exemplos de corpo (JSON)

```json
// POST /clientes
{ "nome": "Diego Rocha", "cpf": "444.555.666-77", "email": "diego@email.com", "telefone": "(85) 97777-0000" }

// POST /cnhs
{ "numero": "98765432100", "categoria": "B", "dataValidade": "2030-01-31", "clienteId": 4 }

// POST /categorias
{ "nome": "Luxo", "descricao": "Veículos premium", "valorDiaria": 499.90 }

// POST /veiculos  (acessorioIds e disponivel são opcionais)
{ "placa": "XYZ9A87", "modelo": "HB20", "marca": "Hyundai", "ano": 2024, "cor": "Azul",
  "disponivel": true, "categoriaId": 1, "acessorioIds": [1, 3] }

// POST /acessorios
{ "nome": "Rack de bicicleta", "valorAdicional": 35.00 }
```

Exemplos completos de todas as requisições: **`requests.http`** (IntelliJ / VS Code com
extensão *REST Client*) ou importe **`locadora.postman_collection.json`** no Postman.

---

## 7. Regras de negócio e validações

- Campos obrigatórios e formatos validados com `@NotBlank`, `@Email`, `@Size`, `@Pattern`, `@NotNull`...
- **CPF único** (normalizado para `000.000.000-00`) e **placa única** (normalizada para maiúsculas, sem hífen).
- Número da CNH único e **apenas uma CNH por cliente**.
- **Não é permitido excluir uma Categoria que tenha veículos** → 400 com mensagem explicativa.
- Excluir um Cliente exclui também a CNH dele (`cascade` + `orphanRemoval`).
- Excluir um Acessório o remove antes de todos os veículos (limpa a tabela de junção).

### Formato dos erros
```json
{
  "timestamp": "2026-12-06T21:18:17.76",
  "status": 400,
  "erro": "Dados inválidos",
  "mensagem": "Um ou mais campos estão inválidos",
  "caminho": "/clientes",
  "campos": { "email": "E-mail inválido", "cpf": "CPF inválido (use 000.000.000-00 ou 11 dígitos)" }
}
```
```json
{ "status": 404, "erro": "Não encontrado", "mensagem": "Veículo com ID 99 não encontrado(a)", ... }
```

---

## 8. Problemas comuns

| Erro | Solução |
|---|---|
| `Access denied for user 'root'@'localhost'` | Senha errada: defina `DB_PASSWORD` (seção 2). |
| `Communications link failure` | O MySQL não está rodando. Inicie o serviço. |
| `Public Key Retrieval is not allowed` | Já tratado na URL (`allowPublicKeyRetrieval=true`). |
| `Port 8080 already in use` | Feche o outro programa ou adicione `server.port=8081` no `application.properties`. |
| `release version 17 not supported` | O Maven está usando um JDK antigo: confira `mvn -v` e o `JAVA_HOME`. |
