package com.targetbonus.service;

import com.targetbonus.model.SpecialPayment;
import com.targetbonus.repository.SpecialPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SpecialPaymentService {

    @Autowired
    private SpecialPaymentRepository specialPaymentRepository;

    public List<SpecialPayment> getAllSpecialPayments() {
        return specialPaymentRepository.findAll();
    }

    public Optional<SpecialPayment> getSpecialPaymentById(Long paymentId) {
        return specialPaymentRepository.findById(paymentId);
    }

    public List<SpecialPayment> getPaymentsByRecipientId(String recipientId) {
        return specialPaymentRepository.findByRecipientId(recipientId);
    }

    public List<SpecialPayment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return specialPaymentRepository.findByPaymentDateBetween(startDate, endDate);
    }

    public SpecialPayment createSpecialPayment(String recipientId, String reason, 
                                              BigDecimal amount, LocalDate paymentDate) {
        SpecialPayment payment = new SpecialPayment();
        payment.setRecipientId(recipientId);
        payment.setReason(reason);
        payment.setAmount(amount);
        payment.setPaymentDate(paymentDate != null ? paymentDate : LocalDate.now());

        return specialPaymentRepository.save(payment);
    }

    public SpecialPayment updateSpecialPayment(Long paymentId, String recipientId, String reason,
                                             BigDecimal amount, LocalDate paymentDate) {
        Optional<SpecialPayment> optionalPayment = specialPaymentRepository.findById(paymentId);
        if (optionalPayment.isPresent()) {
            SpecialPayment payment = optionalPayment.get();

            if (recipientId != null) {
                payment.setRecipientId(recipientId);
            }

            if (reason != null) {
                payment.setReason(reason);
            }

            if (amount != null) {
                payment.setAmount(amount);
            }

            if (paymentDate != null) {
                payment.setPaymentDate(paymentDate);
            }

            return specialPaymentRepository.save(payment);
        }
        throw new IllegalArgumentException("Special payment not found with id: " + paymentId);
    }

    public void deleteSpecialPayment(Long paymentId) {
        if (!specialPaymentRepository.existsById(paymentId)) {
            throw new IllegalArgumentException("Special payment not found with id: " + paymentId);
        }
        specialPaymentRepository.deleteById(paymentId);
    }
}

