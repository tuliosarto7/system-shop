package com.shop.system_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shop.system_shop.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

}