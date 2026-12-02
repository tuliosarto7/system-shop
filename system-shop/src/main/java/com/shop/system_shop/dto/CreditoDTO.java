package com.shop.system_shop.dto;

import java.math.BigDecimal;

public record CreditoDTO(Long clienteId, BigDecimal valor, String observacao) {
}
