package com.locadora.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Carteira Nacional de Habilitação.
 * Relacionamento UM-PARA-UM com Cliente (lado dono: possui a coluna cliente_id).
 */
@Entity
@Table(name = "cnh")
public class Cnh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 11)
    private String numero;

    /** Categoria da habilitação: A, B, AB, C, D, E... */
    @Column(nullable = false, length = 3)
    private String categoria;

    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    // @OneToOne: cliente_id é UNIQUE, garantindo 1 CNH por cliente.
    @OneToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false, unique = true)
    private Cliente cliente;

    public Cnh() {
    }

    public Cnh(String numero, String categoria, LocalDate dataValidade, Cliente cliente) {
        this.numero = numero;
        this.categoria = categoria;
        this.dataValidade = dataValidade;
        this.cliente = cliente;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate dataValidade) { this.dataValidade = dataValidade; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
