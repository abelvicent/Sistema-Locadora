-- =====================================================================
-- Locadora de Veículos - Script do banco de dados (MySQL 8)
-- Arquivo apenas para DOCUMENTAÇÃO/ENTREGA.
-- A aplicação cria as tabelas sozinha (spring.jpa.hibernate.ddl-auto=update).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS locadora_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE locadora_db;

-- ---------------------------------------------------------------------
-- CLIENTE
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    cpf       VARCHAR(14)  NOT NULL,
    email     VARCHAR(100) NOT NULL,
    telefone  VARCHAR(20),
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uk_cliente_cpf UNIQUE (cpf)
);

-- ---------------------------------------------------------------------
-- CNH  (UM-PARA-UM com cliente: cliente_id é FK + UNIQUE)
-- ---------------------------------------------------------------------
CREATE TABLE cnh (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    numero         VARCHAR(11) NOT NULL,
    categoria      VARCHAR(3)  NOT NULL,
    data_validade  DATE        NOT NULL,
    cliente_id     BIGINT      NOT NULL,
    CONSTRAINT pk_cnh PRIMARY KEY (id),
    CONSTRAINT uk_cnh_numero UNIQUE (numero),
    CONSTRAINT uk_cnh_cliente UNIQUE (cliente_id),
    CONSTRAINT fk_cnh_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
);

-- ---------------------------------------------------------------------
-- CATEGORIA
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(50)    NOT NULL,
    descricao     VARCHAR(255),
    valor_diaria  DECIMAL(10, 2) NOT NULL,
    CONSTRAINT pk_categoria PRIMARY KEY (id),
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
);

-- ---------------------------------------------------------------------
-- VEICULO  (MUITOS-PARA-UM com categoria: categoria_id é FK)
-- ---------------------------------------------------------------------
CREATE TABLE veiculo (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    placa         VARCHAR(8)  NOT NULL,
    modelo        VARCHAR(50) NOT NULL,
    marca         VARCHAR(50) NOT NULL,
    ano           INT         NOT NULL,
    cor           VARCHAR(30),
    disponivel    BIT         NOT NULL DEFAULT 1,
    categoria_id  BIGINT      NOT NULL,
    CONSTRAINT pk_veiculo PRIMARY KEY (id),
    CONSTRAINT uk_veiculo_placa UNIQUE (placa),
    CONSTRAINT fk_veiculo_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

-- ---------------------------------------------------------------------
-- ACESSORIO
-- ---------------------------------------------------------------------
CREATE TABLE acessorio (
    id               BIGINT         NOT NULL AUTO_INCREMENT,
    nome             VARCHAR(50)    NOT NULL,
    valor_adicional  DECIMAL(10, 2) NOT NULL,
    CONSTRAINT pk_acessorio PRIMARY KEY (id),
    CONSTRAINT uk_acessorio_nome UNIQUE (nome)
);

-- ---------------------------------------------------------------------
-- VEICULO_ACESSORIO  (tabela de junção do MUITOS-PARA-MUITOS)
-- ---------------------------------------------------------------------
CREATE TABLE veiculo_acessorio (
    veiculo_id    BIGINT NOT NULL,
    acessorio_id  BIGINT NOT NULL,
    CONSTRAINT pk_veiculo_acessorio PRIMARY KEY (veiculo_id, acessorio_id),
    CONSTRAINT fk_va_veiculo   FOREIGN KEY (veiculo_id)   REFERENCES veiculo (id),
    CONSTRAINT fk_va_acessorio FOREIGN KEY (acessorio_id) REFERENCES acessorio (id)
);
