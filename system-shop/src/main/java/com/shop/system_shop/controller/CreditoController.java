package com.shop.system_shop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.shop.system_shop.dto.CreditoDTO;
import com.shop.system_shop.dto.CreditoResponse;
import com.shop.system_shop.service.CreditoService;

@RestController
@RequestMapping("/credito")
public class CreditoController {

    private final CreditoService creditoService;

    public CreditoController(CreditoService creditoService) {
        this.creditoService = creditoService;
    }

    @GetMapping
    public List<CreditoResponse> listar() {
        return creditoService.listarCreditos();
    }

    @PostMapping
    public CreditoResponse lancar(@RequestBody CreditoDTO dto) {
        return creditoService.lancarCredito(dto);
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Long id) {
        creditoService.excluirCredito(id);
    }
}
