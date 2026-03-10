package com.shop.system_shop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.shop.system_shop.dto.VendaDTO;
import com.shop.system_shop.model.Venda;
import com.shop.system_shop.service.VendaService;

@RestController
@RequestMapping("/venda")
public class VendaController {

    private final VendaService vendaService;


    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @GetMapping
    public List<Venda> listarVendas(){
        return vendaService.listarVendas();
    }

    @GetMapping("/{id}")
    public Venda buscarVenda(@PathVariable Long id){
        return vendaService.buscarVendaPorId(id);
    }

    @DeleteMapping("/{id}")
    public void cancelarVenda(@PathVariable Long id){
        vendaService.cancelarVenda(id);
    }


    @PostMapping
    public Venda criarVenda(@RequestBody VendaDTO dto){
    return vendaService.criarVenda(dto);
    }


}
