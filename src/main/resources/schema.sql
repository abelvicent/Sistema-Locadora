

CREATE DATABASE IF NOT EXISTS locadora
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE locadora;

##Tabela de categorias
CREATE TABLE IF NOT EXISTS categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(50) NOT NULL,
    descricao VARCHAR(255),
    valor_diaria DECIMAL(10,2) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE (nome)
);

## Tabela de clientes
CREATE TABLE IF NOT EXISTS cliente (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL,
    email VARCHAR(150) NOT NULL,
    telefone VARCHAR(30) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE (cpf),
    UNIQUE (email)
);

## Tabela de CNHs
CREATE TABLE IF NOT EXISTS cnh (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero VARCHAR(30) NOT NULL,
    categoria VARCHAR(10) NOT NULL,
    data_validade DATE NOT NULL,
    cliente_id BIGINT NOT NULL,

    PRIMARY KEY (id),
    UNIQUE (numero),
    UNIQUE (cliente_id),

    CONSTRAINT fk_cnh_cliente
    FOREIGN KEY (cliente_id)
    REFERENCES cliente(id)
    ON DELETE CASCADE
);

## Tabela de veículos
CREATE TABLE IF NOT EXISTS veiculo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    placa VARCHAR(8) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    ano INT NOT NULL,
    cor VARCHAR(30),
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    categoria_id BIGINT NOT NULL,

    PRIMARY KEY (id),
    UNIQUE (placa),

    CONSTRAINT fk_veiculo_categoria
    FOREIGN KEY (categoria_id)
    REFERENCES categoria(id)
);

## Tabela de acessórios
CREATE TABLE IF NOT EXISTS acessorio (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(80) NOT NULL,
    valor_adicional DECIMAL(10,2) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE (nome)
);

## Relacionamento entre veículos e acessórios
CREATE TABLE IF NOT EXISTS veiculo_acessorio (
    veiculo_id BIGINT NOT NULL,
    acessorio_id BIGINT NOT NULL,

    PRIMARY KEY (veiculo_id, acessorio_id),

    CONSTRAINT fk_va_veiculo
    FOREIGN KEY (veiculo_id)
    REFERENCES veiculo(id)
    ON DELETE CASCADE,

    CONSTRAINT fk_va_acessorio
    FOREIGN KEY (acessorio_id)
    REFERENCES acessorio(id)
    ON DELETE CASCADE
);
