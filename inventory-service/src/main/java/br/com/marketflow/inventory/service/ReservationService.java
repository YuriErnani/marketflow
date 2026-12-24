package br.com.marketflow.inventory.service;

import br.com.marketflow.inventory.dto.ReservationItemDTO;
import br.com.marketflow.inventory.dto.ReservationRequestDTO;
import br.com.marketflow.inventory.entity.MovementType;
import br.com.marketflow.inventory.entity.Stock;
import br.com.marketflow.inventory.entity.StockMovement;
import br.com.marketflow.inventory.exception.ReservationClosedException;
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

        var items = request
                .items()
                .stream()
                .sorted(Comparator.comparing(ReservationItemDTO::productId))
                .toList();

        var stocks = items
                .stream()
                .map(item -> lockStock(item.productId()))
                .toList();

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.RESERVATION)) {
            log.info("Order {} already has a reservation. Ignoring duplicate request.", orderId);

            return;
        }

        for (int i = 0; i < items.size(); i++) {
            var item = items.get(i);

            stocks.get(i).reserve(item.quantity());

            stockMovementRepository.save(new StockMovement(item.productId(), MovementType.RESERVATION, item.quantity(), orderId));
        }

        log.info("Stock reserved for order {}.", orderId);
    }

    @Transactional
    public void release(Long orderId) {
        var reservations = stockMovementRepository.findByOrderIdAndTypeOrderByProductIdAsc(orderId, MovementType.RESERVATION);

        if (reservations.isEmpty())
            throw new ReservationNotFoundException();

        var stocks = reservations
                .stream()
                .map(reservation -> lockStock(reservation.getProductId()))
                .toList();

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.RELEASE)) {
            log.info("Order {} was already released. Ignoring duplicate request.", orderId);

            return;
        }

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.WRITE_OFF))
            throw new ReservationClosedException("This reservation was already confirmed and cannot be released.");

        for (int i = 0; i < reservations.size(); i++) {
            var reservation = reservations.get(i);

            stocks.get(i).release(reservation.getQuantity());

            stockMovementRepository.save(new StockMovement(reservation.getProductId(), MovementType.RELEASE, reservation.getQuantity(), orderId));
        }

        log.info("Stock released for order {}.", orderId);
    }

    @Transactional
    public void confirm(Long orderId) {
        var reservations = stockMovementRepository.findByOrderIdAndTypeOrderByProductIdAsc(orderId, MovementType.RESERVATION);

        if (reservations.isEmpty())
            throw new ReservationNotFoundException();

        var stocks = reservations
                .stream()
                .map(reservation -> lockStock(reservation.getProductId()))
                .toList();

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.WRITE_OFF)) {
            log.info("Order {} was already confirmed. Ignoring duplicate request.", orderId);

            return;
        }

        if (stockMovementRepository.existsByOrderIdAndType(orderId, MovementType.RELEASE))
            throw new ReservationClosedException("This reservation was already released and cannot be confirmed.");

        for (int i = 0; i < reservations.size(); i++) {
            var reservation = reservations.get(i);

            stocks.get(i).writeOff(reservation.getQuantity());

            stockMovementRepository.save(new StockMovement(reservation.getProductId(), MovementType.WRITE_OFF, reservation.getQuantity(), orderId));
        }

        log.info("Stock written off for order {}.", orderId);
    }

    private Stock lockStock(Long productId) {
        return stockRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(StockNotFoundException::new);
    }

}