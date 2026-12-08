package com.locadora.service;

import com.locadora.dto.ClienteRequest;
import com.locadora.dto.ClienteResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Cliente;
import com.locadora.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Regras de negócio de Cliente. */
@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll().stream().map(ClienteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return ClienteResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest dto) {
        String cpf = formatarCpf(dto.cpf());
        if (repository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com o CPF " + cpf);
        }
        Cliente cliente = new Cliente(dto.nome(), cpf, dto.email(), dto.telefone());
        return ClienteResponse.from(repository.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest dto) {
        Cliente cliente = buscarEntidade(id);
        String cpf = formatarCpf(dto.cpf());
        if (repository.existsByCpfAndIdNot(cpf, id)) {
            throw new RegraNegocioException("Já existe outro cliente cadastrado com o CPF " + cpf);
        }
        cliente.setNome(dto.nome());
        cliente.setCpf(cpf);
        cliente.setEmail(dto.email());
        cliente.setTelefone(dto.telefone());
        return ClienteResponse.from(cliente); // alterações salvas automaticamente ao fim da transação
    }

    /** Excluir o cliente também exclui a CNH dele (cascade). */
    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    /** Usado também por outros services (ex.: CnhService). */
    public Cliente buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    /** Padroniza o CPF no formato 000.000.000-00 (garante a unicidade). */
    private String formatarCpf(String cpf) {
        String d = cpf.replaceAll("\\D", "");
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }
}
