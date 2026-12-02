package com.shop.system_shop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.shop.system_shop.dto.RepasseResponse;
import com.shop.system_shop.service.RepasseService;

@RestController
@RequestMapping("/repasse")
public class RepasseController {

    private final RepasseService repasseService;

    public RepasseController(RepasseService repasseService) {
        this.repasseService = repasseService;
    }

    @GetMapping
    public List<RepasseResponse> listar() {
        return repasseService.listarRepasses();
    }

    @PutMapping("/{id}/pagar")
    public RepasseResponse pagar(@PathVariable Long id) {
        return repasseService.pagar(id);
    }

    @PutMapping("/{id}/desfazer-pagamento")
    public RepasseResponse desfazerPagamento(@PathVariable Long id) {
        return repasseService.desfazerPagamento(id);
    }
}
