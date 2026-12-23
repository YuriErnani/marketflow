package br.com.marketflow.inventory.service;

import br.com.marketflow.inventory.dto.ReservationItemDTO;
import br.com.marketflow.inventory.dto.ReservationRequestDTO;
import br.com.marketflow.inventory.entity.MovementType;
import br.com.marketflow.inventory.entity.StockMovement;
import br.com.marketflow.inventory.exception.ReservationNotFoundException;
import br.com.marketflow.inventory.exception.StockNotFoundException;
import br.com.marketflow.inventory.repository.StockMovementRepository;
import br.com.marketflow.inventory.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;

    @Transactional
    public void reserve(ReservationRequestDTO request) {
        var orderId = request.orderId();

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.RESERVATION)) {
            log.info("Order {} already has a reservation. Ignoring duplicate request.", orderId);
            return;
        }

        var items = request
                .items()
                .stream()
                .sorted(Comparator.comparing(ReservationItemDTO::productId))
                .toList();

        for (var item : items) {
            var stock = stockRepository
                    .findByProductIdForUpdate(item.productId())
                    .orElseThrow(StockNotFoundException::new);

            stock.reserve(item.quantity());

            stockMovementRepository.save(new StockMovement(item.productId(), MovementType.RESERVATION, item.quantity(), orderId));
        }

        log.info("Stock reserved for order {}.", orderId);
    }

    @Transactional
    public void release(Long orderId) {
        var reservations = stockMovementRepository.findByOrderIdAndTypeOrderByProductIdAsc(orderId, MovementType.RESERVATION);

        if (reservations.isEmpty())
            throw new ReservationNotFoundException();

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.RELEASE)) {
            log.info("Order {} was already released. Ignoring duplicate request.", orderId);
            return;
        }

        for (var reservation : reservations) {
            var stock = stockRepository
                    .findByProductIdForUpdate(reservation.getProductId())
                    .orElseThrow(StockNotFoundException::new);

            stock.release(reservation.getQuantity());

            stockMovementRepository.save(new StockMovement(reservation.getProductId(), MovementType.RELEASE, reservation.getQuantity(), orderId));
        }

        log.info("Stock released for order {}.", orderId);
    }

}