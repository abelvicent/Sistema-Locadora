package com.locadora.config;

import com.locadora.model.*;
import com.locadora.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Insere dados de exemplo ao iniciar a aplicação,
 * SOMENTE se as tabelas estiverem vazias (não duplica a cada reinício).
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final CategoriaRepository categoriaRepository;
    private final VeiculoRepository veiculoRepository;
    private final AcessorioRepository acessorioRepository;
    private final ClienteRepository clienteRepository;
    private final CnhRepository cnhRepository;

    public DataLoader(CategoriaRepository categoriaRepository, VeiculoRepository veiculoRepository,
                      AcessorioRepository acessorioRepository, ClienteRepository clienteRepository,
                      CnhRepository cnhRepository) {
        this.categoriaRepository = categoriaRepository;
        this.veiculoRepository = veiculoRepository;
        this.acessorioRepository = acessorioRepository;
        this.clienteRepository = clienteRepository;
        this.cnhRepository = cnhRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        boolean bancoVazio = categoriaRepository.count() == 0 && veiculoRepository.count() == 0
                && acessorioRepository.count() == 0 && clienteRepository.count() == 0
                && cnhRepository.count() == 0;
        if (!bancoVazio) {
            log.info("Banco já possui dados: carga inicial ignorada.");
            return;
        }

        // ---- Categorias ----
        Categoria economico = categoriaRepository.save(
                new Categoria("Econômico", "Carros compactos e econômicos", new BigDecimal("89.90")));
        Categoria suv = categoriaRepository.save(
                new Categoria("SUV", "Utilitários esportivos, ideais para família", new BigDecimal("189.90")));
        Categoria executivo = categoriaRepository.save(
                new Categoria("Executivo", "Sedãs confortáveis para viagens de negócios", new BigDecimal("259.90")));

        // ---- Acessórios ----
        Acessorio gps = acessorioRepository.save(new Acessorio("GPS", new BigDecimal("15.00")));
        Acessorio cadeirinha = acessorioRepository.save(new Acessorio("Cadeirinha", new BigDecimal("20.00")));
        Acessorio wifi = acessorioRepository.save(new Acessorio("Wi-Fi", new BigDecimal("25.00")));
        Acessorio bagageiro = acessorioRepository.save(new Acessorio("Bagageiro", new BigDecimal("30.00")));

        // ---- Veículos (com acessórios vinculados) ----
        Veiculo mobi = new Veiculo("ABC1D23", "Mobi", "Fiat", 2023, "Branco", true, economico);
        mobi.adicionarAcessorio(gps);

        Veiculo onix = new Veiculo("BRA2E19", "Onix", "Chevrolet", 2022, "Prata", true, economico);

        Veiculo compass = new Veiculo("QWE4F56", "Compass", "Jeep", 2024, "Preto", true, suv);
        compass.adicionarAcessorio(gps);
        compass.adicionarAcessorio(cadeirinha);
        compass.adicionarAcessorio(bagageiro);

        Veiculo creta = new Veiculo("RTY7G89", "Creta", "Hyundai", 2023, "Vermelho", false, suv);
        creta.adicionarAcessorio(cadeirinha);

        Veiculo corolla = new Veiculo("JKL3H45", "Corolla", "Toyota", 2024, "Cinza", true, executivo);
        corolla.adicionarAcessorio(gps);
        corolla.adicionarAcessorio(wifi);

        veiculoRepository.save(mobi);
        veiculoRepository.save(onix);
        veiculoRepository.save(compass);
        veiculoRepository.save(creta);
        veiculoRepository.save(corolla);

        // ---- Clientes com CNH ----
        criarClienteComCnh("Ana Souza", "111.222.333-44", "ana.souza@email.com", "(85) 98888-1111",
                "12345678901", "B", LocalDate.of(2028, 5, 10));
        criarClienteComCnh("Bruno Lima", "222.333.444-55", "bruno.lima@email.com", "(85) 98888-2222",
                "23456789012", "AB", LocalDate.of(2027, 11, 20));
        criarClienteComCnh("Carla Mendes", "333.444.555-66", "carla.mendes@email.com", "(85) 98888-3333",
                "34567890123", "B", LocalDate.of(2029, 2, 15));

        log.info("Dados iniciais inseridos: 3 categorias, 5 veículos, 4 acessórios, 3 clientes com CNH.");
    }

    private void criarClienteComCnh(String nome, String cpf, String email, String telefone,
                                    String numeroCnh, String categoriaCnh, LocalDate validade) {
        Cliente cliente = clienteRepository.save(new Cliente(nome, cpf, email, telefone));
        Cnh cnh = new Cnh(numeroCnh, categoriaCnh, validade, cliente);
        cliente.setCnh(cnh);
        cnhRepository.save(cnh);
    }
}
