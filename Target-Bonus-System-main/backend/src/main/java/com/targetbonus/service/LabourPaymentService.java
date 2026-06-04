package com.targetbonus.service;

import com.targetbonus.model.Labour;
import com.targetbonus.model.LabourPayment;
import com.targetbonus.repository.LabourPaymentRepository;
import com.targetbonus.repository.LabourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LabourPaymentService {

    @Autowired
    private LabourPaymentRepository labourPaymentRepository;

    @Autowired
    private LabourRepository labourRepository;

    public List<LabourPayment> getAllLabourPayments() {
        return labourPaymentRepository.findAll();
    }

    public Optional<LabourPayment> getLabourPaymentById(Long paymentId) {
        return labourPaymentRepository.findById(paymentId);
    }

    public List<LabourPayment> getPaymentsByEmployeeId(String employeeId) {
        return labourPaymentRepository.findByLabour_EmployeeId(employeeId);
    }

    public List<LabourPayment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return labourPaymentRepository.findByPaymentDateBetween(startDate, endDate);
    }

    public LabourPayment createLabourPayment(String employeeId, String cargoCode, LocalDate paymentDate) {
        Labour labour = labourRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Labour not found: " + employeeId));

        LabourPayment payment = new LabourPayment();
        payment.setLabour(labour);
        payment.setCargoCode(cargoCode);
        payment.setAmount(BigDecimal.ZERO);
        payment.setPaymentDate(paymentDate != null ? paymentDate : LocalDate.now());
        return labourPaymentRepository.save(payment);
    }

    public LabourPayment updateLabourPayment(Long paymentId, String employeeId,
                                             String cargoCode, LocalDate paymentDate) {
        LabourPayment payment = labourPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Labour payment not found: " + paymentId));

        if (employeeId != null) {
            Labour labour = labourRepository.findById(employeeId)
                    .orElseThrow(() -> new IllegalArgumentException("Labour not found: " + employeeId));
            payment.setLabour(labour);
        }
        if (cargoCode != null) {
            payment.setCargoCode(cargoCode);
        }
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate);
        }
        return labourPaymentRepository.save(payment);
    }

    public void deleteLabourPayment(Long paymentId) {
        if (!labourPaymentRepository.existsById(paymentId)) {
            throw new IllegalArgumentException("Labour payment not found: " + paymentId);
        }
        labourPaymentRepository.deleteById(paymentId);
    }
}
