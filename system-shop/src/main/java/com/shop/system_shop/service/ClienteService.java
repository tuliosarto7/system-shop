package com.shop.system_shop.service;
import org.springframework.stereotype.Service;

import com.shop.system_shop.dto.ClienteDTO;
import com.shop.system_shop.exception.ClienteNaoEncontradoException;
import com.shop.system_shop.exception.RegraDeNegocioException;
import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.repository.ClienteRepository;

import java.util.List;

@Service
public class ClienteService {
    
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listarclientes() {
        return clienteRepository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
    }


    public Cliente CriarCliente(ClienteDTO dto) {

        exigirNome(dto);

        Cliente cliente = new Cliente();
        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        cliente.setData_cadastro(dto.getData_cadastro());

        return clienteRepository.save(cliente);
    }

    private void exigirNome(ClienteDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do cliente");
        }
    }

    public void deleteCliente(Long id) {
        clienteRepository.deleteById(id);
    }

    public Cliente atualizarCliente(Long id, ClienteDTO dto) {
        
        exigirNome(dto);

        Cliente cliente = buscarPorId(id);

        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());

        return clienteRepository.save(cliente);

    }

}
