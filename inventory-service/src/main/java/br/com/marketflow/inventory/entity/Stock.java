package br.com.marketflow.inventory.entity;

import br.com.marketflow.inventory.exception.InsufficientStockException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stocks")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false, unique = true, updatable = false)
    private Long productId;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    public Stock(Long productId) {
        this.productId = productId;
        this.availableQuantity = 0;
        this.reservedQuantity = 0;
    }

    public void addEntry(int quantity) {
        this.availableQuantity += quantity;
    }

    public void reserve(int quantity) {
        if (quantity > availableQuantity)
            throw new InsufficientStockException(productId, availableQuantity, quantity);

        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
    }

    public void release(int quantity) {
        this.reservedQuantity -= quantity;
        this.availableQuantity += quantity;
    }

    public void writeOff(int quantity) {
        this.reservedQuantity -= quantity;
    }

}