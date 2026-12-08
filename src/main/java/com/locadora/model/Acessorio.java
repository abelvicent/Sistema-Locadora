package com.locadora.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Acessório opcional (GPS, Cadeirinha, Wi-Fi...).
 * Relacionamento MUITOS-PARA-MUITOS com Veiculo (lado inverso).
 */
@Entity
@Table(name = "acessorio")
public class Acessorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    @Column(name = "valor_adicional", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorAdicional;

    // Lado inverso do @ManyToMany: quem controla a tabela de junção é Veiculo.
    @ManyToMany(mappedBy = "acessorios")
    private Set<Veiculo> veiculos = new HashSet<>();

    public Acessorio() {
    }

    public Acessorio(String nome, BigDecimal valorAdicional) {
        this.nome = nome;
        this.valorAdicional = valorAdicional;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public BigDecimal getValorAdicional() { return valorAdicional; }
    public void setValorAdicional(BigDecimal valorAdicional) { this.valorAdicional = valorAdicional; }

    public Set<Veiculo> getVeiculos() { return veiculos; }
    public void setVeiculos(Set<Veiculo> veiculos) { this.veiculos = veiculos; }
}
