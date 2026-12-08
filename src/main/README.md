# 🚗 Sistema de Gerenciamento — Locadora de Veículos

Sistema web completo para o gerenciamento de uma locadora de veículos, desenvolvido com **Spring Boot** e **MySQL**. O projeto implementa operações de **CRUD completo** (listar, cadastrar, atualizar e excluir) com validações de regras de negócio, tratamento global de exceções e relacionamentos entre entidades (`1:1`, `1:N`, `N:1` e `N:N`), além de uma interface web integrada.

---

## 🛠️ Tecnologias Utilizadas

* **Java 17**
* **Spring Boot 3+** (Spring Web, Spring Data JPA, Bean Validation)
* **MySQL** (Banco de dados relacional)
* **Maven** (Gerenciador de dependências)
* **HTML5 / CSS3 / JavaScript (Fetch API)** (Interface web)

---

## 🗄️ Modelo de Entidades e Relacionamentos

O banco de dados é estruturado em 5 entidades principais e uma tabela associativa (`veiculo_acessorio`):

| Entidade | Atributos Principais | Relacionamento |
| :--- | :--- | :--- |
| **Cliente** | `id`, `nome`, `cpf`, `email`, `telefone` | **1:1** com `Cnh` (exclusão em cascata) |
| **Cnh** | `id`, `numero`, `categoria`, `dataValidade` | **1:1** com `Cliente` |
| **Categoria** | `id`, `nome`, `descricao`, `valorDiaria` | **1:N** com `Veiculo` |
| **Veiculo** | `id`, `placa`, `modelo`, `marca`, `ano`, `cor`, `disponivel` | **N:1** com `Categoria` \| **N:N** com `Acessorio` |
| **Acessorio** | `id`, `nome`, `valorAdicional` | **N:N** com `Veiculo` (via `veiculo_acessorio`) |

### Diagrama Simplificado (DER)

```text
+-------------+       1:1       +-------------+
|   Cliente   |-----------------|     Cnh     |
+-------------+                 +-------------+

+-------------+       1:N       +-------------+       N:N       +-------------+
|  Categoria  |----------------<|   Veiculo   |>---------------<|  Acessorio  |
+-------------+                 +-------------+                 +-------------+
                                       |                               |
                                       +-----[ veiculo_acessorio ]-----+
```

---

## ⚙️ Pré-requisitos e Como Rodar o Projeto

### 1. Pré-requisitos
* **Java JDK 17** ou superior instalado.
* **Maven** instalado (ou uso do wrapper `./mvnw`).
* **MySQL Server** em execução.

### 2. Configuração do Banco de Dados
1. Crie um banco de dados no MySQL (ou utilize o arquivo `schema.sql` incluído no projeto para criar a estrutura).
2. Verifique as credenciais de acesso no arquivo `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/locadora?createDatabaseIfNotExist=true
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
   spring.jpa.hibernate.ddl-auto=update
   ```

### 3. Executando a Aplicação
No terminal, na raiz do projeto (onde está o `pom.xml`), execute:

```bash
mvn spring-boot:run
```

Após iniciar:
* **API REST:** `http://localhost:8080`
* **Interface Web:** Abra `http://localhost:8080` no navegador (ou o arquivo `index.html`).
* **Testes de API:** Utilize o arquivo `requests.http` (compatível com VS Code REST Client / IntelliJ HTTP Client).

---

## 🔌 Endpoints da API REST

Todas as respostas de erro seguem um padrão JSON unificado em português (`400 Bad Request` para validações/regras de negócio e `404 Not Found` para IDs inexistentes).

### 📂 Categorias (`/categorias`)
* `GET /categorias` — Lista todas as categorias e a quantidade de veículos em cada uma.
* `GET /categorias/{id}` — Busca uma categoria por ID.
* `GET /categorias/{id}/veiculos` — Lista todos os veículos vinculados a uma categoria (`1:N`).
* `POST /categorias` — Cadastra uma nova categoria (nome único).
* `PUT /categorias/{id}` — Atualiza os dados de uma categoria.
* `DELETE /categorias/{id}` — Exclui uma categoria (bloqueado se houver veículos vinculados).

### 🚙 Veículos (`/veiculos`)
* `GET /veiculos` — Lista todos os veículos da frota.
* `GET /veiculos/{id}` — Busca um veículo por ID.
* `POST /veiculos` — Cadastra um veículo (normaliza placa para maiúsculas sem hífen).
* `PUT /veiculos/{id}` — Atualiza os dados de um veículo.
* `DELETE /veiculos/{id}` — Exclui um veículo e desfaz vínculos com acessórios.
* `POST /veiculos/{id}/acessorios/{acessorioId}` — Vincula um acessório a um veículo (`N:N`).
* `DELETE /veiculos/{id}/acessorios/{acessorioId}` — Desvincula um acessório de um veículo.

### 👤 Clientes (`/clientes`)
* `GET /clientes` — Lista todos os clientes.
* `GET /clientes/{id}` — Busca um cliente por ID.
* `POST /clientes` — Cadastra um cliente (valida e padroniza CPF no formato `000.000.000-00`).
* `PUT /clientes/{id}` — Atualiza os dados de um cliente.
* `DELETE /clientes/{id}` — Exclui um cliente (e sua CNH associada).

### 🪪 CNH (`/cnhs`)
* `GET /cnhs` — Lista todas as CNHs cadastradas.
* `GET /cnhs/{id}` — Busca uma CNH por ID.
* `POST /cnhs` — Cadastra uma CNH vinculada a um cliente (`1:1`).
* `PUT /cnhs/{id}` — Atualiza dados ou vínculo de uma CNH.
* `DELETE /cnhs/{id}` — Exclui uma CNH e libera o vínculo com o cliente.

### 🧩 Acessórios (`/acessorios`)
* `GET /acessorios` — Lista todos os acessórios disponíveis.
* `GET /acessorios/{id}` — Busca um acessório por ID.
* `POST /acessorios` — Cadastra um novo acessório.
* `PUT /acessorios/{id}` — Atualiza um acessório.
* `DELETE /acessorios/{id}` — Exclui um acessório e o remove dos veículos associados.

---

## 👥 Divisão do Trabalho em Grupo (Fluxo Git)

O projeto foi dividido em **4 entregas sequenciais** para garantir que todas as contribuições sejam registradas individualmente no histórico de commits do GitHub:

| Parte | Escopo | Relacionamento | Integrante |
| :--- | :--- | :---: | :--- |
| **Parte 1** | Estrutura base, tratamento global de erros, `Categoria` e `Veiculo` | `1:N` / `N:1` | *Nome do Integrante 1* |
| **Parte 2** | Entidades `Cliente` e `Cnh` com validações de CPF e unicidade | `1:1` | *Nome do Integrante 2* |
| **Parte 3** | Entidade `Acessorio`, vínculo com `Veiculo` e carga de dados iniciais | `N:N` | *Nome do Integrante 3* |
| **Parte 4** | Interface web (`index.html`), documentação (`README.md`), `schema.sql` e testes | — | *Nome do Integrante 4* |

### Regras de Colaboração
1. **Ordem obrigatória:** `Parte 1 ➔ Parte 2 ➔ Parte 3 ➔ Parte 4`.
2. **Sincronização:** Sempre execute `git pull` antes de extrair os arquivos da sua parte na raiz do projeto.
3. **Autoria:** Certifique-se de configurar `user.name` e `user.email` correspondentes à sua conta do GitHub antes de realizar o `commit` e o `push`.