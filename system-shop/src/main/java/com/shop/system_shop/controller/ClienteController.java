package com.shop.system_shop.controller;

import com.shop.system_shop.dto.ClienteDTO;
import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.service.ClienteService;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cliente")
public class ClienteController {
    
    private final ClienteService clienteService;

    public ClienteController (ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clienteService.listarclientes();
    }

    @PostMapping
    public Cliente criarCliente(@RequestBody ClienteDTO dto) {
        return clienteService.CriarCliente(dto);
    }

    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Long id, @RequestBody ClienteDTO dto){
        return clienteService.atualizarCliente(id, dto);
    }


    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id){
        clienteService.deleteCliente(id);
    }


}


