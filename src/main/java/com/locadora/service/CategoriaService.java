package com.locadora.service;

import com.locadora.dto.CategoriaRequest;
import com.locadora.dto.CategoriaResponse;
import com.locadora.dto.VeiculoResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Categoria;
import com.locadora.model.Veiculo;
import com.locadora.repository.CategoriaRepository;
import com.locadora.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Regras de negócio de Categoria. */
@Service
public class CategoriaService {

    private final CategoriaRepository repository;
    private final VeiculoRepository veiculoRepository;

    public CategoriaService(CategoriaRepository repository, VeiculoRepository veiculoRepository) {
        this.repository = repository;
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        List<CategoriaResponse> respostas = new ArrayList<>();
        for (Categoria categoria : repository.findAll()) {
            respostas.add(CategoriaResponse.from(categoria));
        }
        return respostas;
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarPorId(Long id) {
        return CategoriaResponse.from(buscarEntidade(id));
    }

    /** Lista os veículos de uma categoria (mostra o relacionamento UM-PARA-MUITOS). */
    @Transactional(readOnly = true)
    public List<VeiculoResponse> listarVeiculos(Long id) {
        Categoria categoria = buscarEntidade(id);
        List<VeiculoResponse> respostas = new ArrayList<>();
        for (Veiculo veiculo : categoria.getVeiculos()) {
            respostas.add(VeiculoResponse.from(veiculo));
        }
        return respostas;
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest dto) {
        if (repository.existsByNomeIgnoreCase(dto.nome())) {
            throw new RegraNegocioException("Já existe uma categoria com o nome " + dto.nome());
        }
        Categoria categoria = new Categoria(dto.nome(), dto.descricao(), dto.valorDiaria());
        return CategoriaResponse.from(repository.save(categoria));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest dto) {
        Categoria categoria = buscarEntidade(id);
        if (repository.existsByNomeIgnoreCaseAndIdNot(dto.nome(), id)) {
            throw new RegraNegocioException("Já existe outra categoria com o nome " + dto.nome());
        }
        categoria.setNome(dto.nome());
        categoria.setDescricao(dto.descricao());
        categoria.setValorDiaria(dto.valorDiaria());
        return CategoriaResponse.from(categoria);
    }

    /** Regra: não é permitido excluir categoria que ainda possui veículos. */
    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarEntidade(id);
        if (veiculoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Não é possível excluir a categoria '" + categoria.getNome()
                    + "' pois ela possui veículos vinculados. Remova ou mude a categoria dos veículos primeiro.");
        }
        repository.delete(categoria);
    }

    public Categoria buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }
}
