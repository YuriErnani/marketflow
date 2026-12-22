package br.com.marketflow.inventory.repository;

import br.com.marketflow.inventory.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    boolean existsByProductId(Long productId);

}