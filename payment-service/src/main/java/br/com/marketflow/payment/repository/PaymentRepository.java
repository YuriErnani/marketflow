package br.com.marketflow.payment.repository;

import br.com.marketflow.payment.entity.Payment;
import br.com.marketflow.payment.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderIdAndStatus(Long orderId, PaymentStatus status);

    List<Payment> findByOrderIdOrderByCreatedAtDescIdDesc(Long orderId);

    Page<Payment> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

}