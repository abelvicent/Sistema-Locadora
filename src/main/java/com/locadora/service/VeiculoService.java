package com.locadora.service;

import com.locadora.dto.VeiculoRequest;
import com.locadora.dto.VeiculoResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Veiculo;
import com.locadora.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Regras de negócio de Veículo. */
@Service
public class VeiculoService {

    private final VeiculoRepository repository;
    private final CategoriaService categoriaService;

    public VeiculoService(VeiculoRepository repository, CategoriaService categoriaService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar() {
        List<VeiculoResponse> respostas = new ArrayList<>();
        for (Veiculo veiculo : repository.findAll()) {
            respostas.add(VeiculoResponse.from(veiculo));
        }
        return respostas;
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
        repository.delete(buscarEntidade(id));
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
    }

    private Veiculo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo", id));
    }

    /** Padroniza a placa: maiúsculas e sem hífen (ex.: abc-1234 → ABC1234). */
    private String normalizarPlaca(String placa) {
        return placa.replace("-", "").toUpperCase(Locale.ROOT);
    }
}
