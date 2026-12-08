package com.locadora.service;

import com.locadora.dto.AcessorioRequest;
import com.locadora.dto.AcessorioResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Acessorio;
import com.locadora.model.Veiculo;
import com.locadora.repository.AcessorioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Regras de negócio de Acessório. */
@Service
public class AcessorioService {

    private final AcessorioRepository repository;

    public AcessorioService(AcessorioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<AcessorioResponse> listar() {
        return repository.findAll().stream().map(AcessorioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AcessorioResponse buscarPorId(Long id) {
        return AcessorioResponse.from(buscarEntidade(id));
    }

    @Transactional
    public AcessorioResponse criar(AcessorioRequest dto) {
        if (repository.existsByNomeIgnoreCase(dto.nome())) {
            throw new RegraNegocioException("Já existe um acessório com o nome " + dto.nome());
        }
        return AcessorioResponse.from(repository.save(new Acessorio(dto.nome(), dto.valorAdicional())));
    }

    @Transactional
    public AcessorioResponse atualizar(Long id, AcessorioRequest dto) {
        Acessorio acessorio = buscarEntidade(id);
        if (repository.existsByNomeIgnoreCaseAndIdNot(dto.nome(), id)) {
            throw new RegraNegocioException("Já existe outro acessório com o nome " + dto.nome());
        }
        acessorio.setNome(dto.nome());
        acessorio.setValorAdicional(dto.valorAdicional());
        return AcessorioResponse.from(acessorio);
    }

    /** Antes de excluir, remove o acessório de todos os veículos (limpa a tabela de junção). */
    @Transactional
    public void excluir(Long id) {
        Acessorio acessorio = buscarEntidade(id);
        for (Veiculo veiculo : new ArrayList<>(acessorio.getVeiculos())) {
            veiculo.removerAcessorio(acessorio);
        }
        repository.delete(acessorio);
    }

    public Acessorio buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Acessório", id));
    }
}
