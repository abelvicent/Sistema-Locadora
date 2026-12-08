package com.locadora.service;

import com.locadora.dto.CnhRequest;
import com.locadora.dto.CnhResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Cliente;
import com.locadora.model.Cnh;
import com.locadora.repository.CnhRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Regras de negócio de CNH (cada cliente pode ter só uma CNH). */
@Service
public class CnhService {

    private final CnhRepository repository;
    private final ClienteService clienteService;

    public CnhService(CnhRepository repository, ClienteService clienteService) {
        this.repository = repository;
        this.clienteService = clienteService;
    }

    @Transactional(readOnly = true)
    public List<CnhResponse> listar() {
        return repository.findAll().stream().map(CnhResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CnhResponse buscarPorId(Long id) {
        return CnhResponse.from(buscarEntidade(id));
    }

    @Transactional
    public CnhResponse criar(CnhRequest dto) {
        if (repository.existsByNumero(dto.numero())) {
            throw new RegraNegocioException("Já existe uma CNH com o número " + dto.numero());
        }
        if (repository.existsByClienteId(dto.clienteId())) {
            throw new RegraNegocioException("O cliente " + dto.clienteId() + " já possui CNH cadastrada");
        }
        Cliente cliente = clienteService.buscarEntidade(dto.clienteId());
        Cnh cnh = new Cnh(dto.numero(), dto.categoria().toUpperCase(), dto.dataValidade(), cliente);
        cliente.setCnh(cnh); // mantém os dois lados do @OneToOne sincronizados
        return CnhResponse.from(repository.save(cnh));
    }

    @Transactional
    public CnhResponse atualizar(Long id, CnhRequest dto) {
        Cnh cnh = buscarEntidade(id);
        if (repository.existsByNumeroAndIdNot(dto.numero(), id)) {
            throw new RegraNegocioException("Já existe outra CNH com o número " + dto.numero());
        }
        if (repository.existsByClienteIdAndIdNot(dto.clienteId(), id)) {
            throw new RegraNegocioException("O cliente " + dto.clienteId() + " já possui outra CNH cadastrada");
        }
        Cliente novoCliente = clienteService.buscarEntidade(dto.clienteId());
        if (!novoCliente.getId().equals(cnh.getCliente().getId())) {
            cnh.getCliente().setCnh(null); // desvincula do cliente antigo
            novoCliente.setCnh(cnh);
            cnh.setCliente(novoCliente);
        }
        cnh.setNumero(dto.numero());
        cnh.setCategoria(dto.categoria().toUpperCase());
        cnh.setDataValidade(dto.dataValidade());
        return CnhResponse.from(cnh);
    }

    @Transactional
    public void excluir(Long id) {
        Cnh cnh = buscarEntidade(id);
        cnh.getCliente().setCnh(null); // desfaz o vínculo antes de excluir
        repository.delete(cnh);
    }

    private Cnh buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("CNH", id));
    }
}
