package com.locadora.service;

import com.locadora.dto.VeiculoRequest;
import com.locadora.dto.VeiculoResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Acessorio;
import com.locadora.model.Veiculo;
import com.locadora.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Regras de negócio de Veículo (inclui vincular/desvincular acessórios). */
@Service
public class VeiculoService {

    private final VeiculoRepository repository;
    private final CategoriaService categoriaService;
    private final AcessorioService acessorioService;

    public VeiculoService(VeiculoRepository repository, CategoriaService categoriaService,
                          AcessorioService acessorioService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
        this.acessorioService = acessorioService;
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar() {
        return repository.findAll().stream().map(VeiculoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorId(Long id) {
        return VeiculoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public VeiculoResponse criar(VeiculoRequest dto) {
        String placa = normalizarPlaca(dto.placa());
        if (repository.existsByPlaca(placa)) {
            throw new RegraNegocioException("Já existe um veículo com a placa " + placa);
        }
        Veiculo veiculo = new Veiculo();
        preencher(veiculo, dto, placa);
        return VeiculoResponse.from(repository.save(veiculo));
    }

    @Transactional
    public VeiculoResponse atualizar(Long id, VeiculoRequest dto) {
        Veiculo veiculo = buscarEntidade(id);
        String placa = normalizarPlaca(dto.placa());
        if (repository.existsByPlacaAndIdNot(placa, id)) {
            throw new RegraNegocioException("Já existe outro veículo com a placa " + placa);
        }
        preencher(veiculo, dto, placa);
        return VeiculoResponse.from(veiculo);
    }

    @Transactional
    public void excluir(Long id) {
        // Como Veiculo é o dono do @ManyToMany, o Hibernate apaga as linhas de veiculo_acessorio
        repository.delete(buscarEntidade(id));
    }

    /** POST /veiculos/{id}/acessorios/{acessorioId} */
    @Transactional
    public VeiculoResponse vincularAcessorio(Long veiculoId, Long acessorioId) {
        Veiculo veiculo = buscarEntidade(veiculoId);
        Acessorio acessorio = acessorioService.buscarEntidade(acessorioId);
        if (veiculo.getAcessorios().contains(acessorio)) {
            throw new RegraNegocioException("O acessório '" + acessorio.getNome() + "' já está vinculado a este veículo");
        }
        veiculo.adicionarAcessorio(acessorio);
        return VeiculoResponse.from(veiculo);
    }

    /** DELETE /veiculos/{id}/acessorios/{acessorioId} */
    @Transactional
    public void desvincularAcessorio(Long veiculoId, Long acessorioId) {
        Veiculo veiculo = buscarEntidade(veiculoId);
        Acessorio acessorio = acessorioService.buscarEntidade(acessorioId);
        if (!veiculo.getAcessorios().contains(acessorio)) {
            throw new RegraNegocioException("O acessório '" + acessorio.getNome() + "' não está vinculado a este veículo");
        }
        veiculo.removerAcessorio(acessorio);
    }

    /** Copia os dados do DTO para a entidade (usado no criar e no atualizar). */
    private void preencher(Veiculo veiculo, VeiculoRequest dto, String placa) {
        veiculo.setPlaca(placa);
        veiculo.setModelo(dto.modelo());
        veiculo.setMarca(dto.marca());
        veiculo.setAno(dto.ano());
        veiculo.setCor(dto.cor());
        veiculo.setDisponivel(dto.disponivel() == null || dto.disponivel());
        veiculo.setCategoria(categoriaService.buscarEntidade(dto.categoriaId()));

        // Se a lista de acessórios foi enviada, substitui os acessórios atuais
        if (dto.acessorioIds() != null) {
            for (Acessorio a : new ArrayList<>(veiculo.getAcessorios())) {
                veiculo.removerAcessorio(a);
            }
            for (Long acessorioId : dto.acessorioIds()) {
                veiculo.adicionarAcessorio(acessorioService.buscarEntidade(acessorioId));
            }
        }
    }

    private Veiculo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo", id));
    }

    /** Padroniza a placa: maiúsculas e sem hífen (ex.: abc-1234 → ABC1234). */
    private String normalizarPlaca(String placa) {
        return placa.replace("-", "").toUpperCase();
    }
}
