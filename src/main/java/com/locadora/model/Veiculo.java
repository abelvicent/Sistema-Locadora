package com.locadora.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Veículo da frota.
 * - MUITOS-PARA-UM com Categoria (vários veículos pertencem a uma categoria).
 * - MUITOS-PARA-MUITOS com Acessorio (tabela de junção veiculo_acessorio).
 */
@Entity
@Table(name = "veiculo")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 8)
    private String placa;

    @Column(nullable = false, length = 50)
    private String modelo;

    @Column(nullable = false, length = 50)
    private String marca;

    @Column(nullable = false)
    private Integer ano;

    @Column(length = 30)
    private String cor;

    @Column(nullable = false)
    private boolean disponivel = true;

    // @ManyToOne: lado dono; cria a coluna categoria_id (FK) na tabela veiculo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // @ManyToMany: lado dono; define a tabela de junção veiculo_acessorio.
    @ManyToMany
    @JoinTable(
            name = "veiculo_acessorio",
            joinColumns = @JoinColumn(name = "veiculo_id"),
            inverseJoinColumns = @JoinColumn(name = "acessorio_id"))
    private Set<Acessorio> acessorios = new HashSet<>();

    public Veiculo() {
    }

    public Veiculo(String placa, String modelo, String marca, Integer ano, String cor,
                   boolean disponivel, Categoria categoria) {
        this.placa = placa;
        this.modelo = modelo;
        this.marca = marca;
        this.ano = ano;
        this.cor = cor;
        this.disponivel = disponivel;
        this.categoria = categoria;
    }

    /** Vincula um acessório mantendo os dois lados do relacionamento sincronizados. */
    public void adicionarAcessorio(Acessorio acessorio) {
        acessorios.add(acessorio);
        acessorio.getVeiculos().add(this);
    }

    /** Desvincula um acessório mantendo os dois lados sincronizados. */
    public void removerAcessorio(Acessorio acessorio) {
        acessorios.remove(acessorio);
        acessorio.getVeiculos().remove(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Set<Acessorio> getAcessorios() { return acessorios; }
    public void setAcessorios(Set<Acessorio> acessorios) { this.acessorios = acessorios; }
}
