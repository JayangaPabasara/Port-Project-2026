package com.targetbonus.service;

import com.targetbonus.model.NonLabour;
import com.targetbonus.model.NonLabourPayment;
import com.targetbonus.model.Vessel;
import com.targetbonus.repository.NonLabourPaymentRepository;
import com.targetbonus.repository.NonLabourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class NonLabourPaymentService {

    @Autowired
    private NonLabourPaymentRepository nonLabourPaymentRepository;

    @Autowired
    private NonLabourRepository nonLabourRepository;

    public List<NonLabourPayment> getAllNonLabourPayments() {
        return nonLabourPaymentRepository.findAll();
    }

    public Optional<NonLabourPayment> getNonLabourPaymentById(Long paymentId) {
        return nonLabourPaymentRepository.findById(paymentId);
    }

    public List<NonLabourPayment> getPaymentsByLabourId(String labourId) {
        return nonLabourPaymentRepository.findByNonLabour_EmployeeId(labourId);
    }

    public List<NonLabourPayment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return nonLabourPaymentRepository.findByPaymentDateBetween(startDate, endDate);
    }

    public NonLabourPayment createNonLabourPayment(String employeeId, String cargoCode,
                                                   LocalDate paymentDate) {
        NonLabour nonLabour = nonLabourRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Non-Labour employee not found: " + employeeId));

        Vessel vessel = nonLabour.getVessel();
        if (vessel == null) {
            throw new IllegalArgumentException(
                    "Non-Labour employee is not assigned to a vessel: " + employeeId);
        }

        BigDecimal b1 = new BigDecimal("0.50");
        BigDecimal b2 = new BigDecimal("0.75");

        BigDecimal slab1Bonus = BigDecimal.valueOf(nonLabour.getSlab1Bonus());
        BigDecimal slab2Bonus = BigDecimal.valueOf(nonLabour.getSlab2Bonus());
        BigDecimal grandTotalBonus = slab1Bonus.multiply(b1).add(slab2Bonus.multiply(b2));

        LocalDate date = paymentDate != null ? paymentDate : LocalDate.now();

        NonLabourPayment payment = new NonLabourPayment();
        payment.setNonLabour(nonLabour);
        payment.setHutchCount(1);
        payment.setAmount(slab1Bonus.add(slab2Bonus));
        payment.setBonusB1(b1);
        payment.setBonusB2(b2);
        payment.setGrandTotalBonus(grandTotalBonus);
        payment.setPaymentDate(date);
        payment.setPaymentMonth(date.getYear() + "-" + String.format("%02d", date.getMonthValue()));

        return nonLabourPaymentRepository.save(payment);
    }

    public NonLabourPayment updateNonLabourPayment(Long paymentId, String employeeId,
                                                   String cargoCode, LocalDate paymentDate) {
        NonLabourPayment payment = nonLabourPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Non-Labour payment not found: " + paymentId));

        if (employeeId != null) {
            NonLabour nonLabour = nonLabourRepository.findByEmployeeId(employeeId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Non-Labour employee not found: " + employeeId));
            payment.setNonLabour(nonLabour);
        }
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate);
        }
        return nonLabourPaymentRepository.save(payment);
    }

    public void deleteNonLabourPayment(Long paymentId) {
        if (!nonLabourPaymentRepository.existsById(paymentId)) {
            throw new IllegalArgumentException("Non-Labour payment not found: " + paymentId);
        }
        nonLabourPaymentRepository.deleteById(paymentId);
    }
}
