package br.com.marketflow.inventory.repository;

import br.com.marketflow.inventory.entity.MovementType;
import br.com.marketflow.inventory.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    Page<StockMovement> findByProductIdOrderByCreatedAtDescIdDesc(Long productId, Pageable pageable);

    boolean existsByOrderIdAndType(Long orderId, MovementType type);

    List<StockMovement> findByOrderIdAndTypeOrderByProductIdAsc(Long orderId, MovementType type);

}