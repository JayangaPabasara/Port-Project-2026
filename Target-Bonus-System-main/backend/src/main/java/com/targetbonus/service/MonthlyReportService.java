package com.targetbonus.service;

import com.targetbonus.model.Employee;
import com.targetbonus.model.LabourBonusPayment;
import com.targetbonus.payload.response.MonthlyReportRow;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.LabourBonusPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MonthlyReportService {

    @Autowired
    private LabourBonusPaymentRepository labourBonusPaymentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Returns report rows for the Labour final payment report.
     * Joins labour_bonus_payments with employees to get serviceToken.
     * Sorted by empNo ascending (same order as the original SLPA paper report).
     *
     * @param month     1–12
     * @param year      e.g. 2026
     * @param payOffice filter by pay office, or null/"ALL" for all offices
     */
    public List<MonthlyReportRow> getLabourReport(int month, int year, String payOffice) {
        List<LabourBonusPayment> payments =
            labourBonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);

        return payments.stream()
            .filter(p -> payOffice == null || payOffice.isBlank()
                      || "ALL".equalsIgnoreCase(payOffice)
                      || payOffice.equalsIgnoreCase(p.getPayOffice()))
            .map(p -> {
                String serviceNo = employeeRepository.findById(p.getEmpNo())
                    .map(Employee::getServiceToken)
                    .orElse("");
                return new MonthlyReportRow(
                    p.getEmpNo(),
                    serviceNo != null ? serviceNo : "",
                    p.getGrandTotal(),
                    p.getEmpName() != null ? p.getEmpName().toUpperCase() : "",
                    p.getPayOffice()
                );
            })
            .sorted(Comparator.comparing(MonthlyReportRow::getEmpNo))
            .collect(Collectors.toList());
    }

    /** Returns a distinct sorted list of pay offices that have payments for the given month/year. */
    public List<String> getAvailablePayOffices(int month, int year) {
        return labourBonusPaymentRepository
            .findByPaymentMonthAndPaymentYear(month, year)
            .stream()
            .map(LabourBonusPayment::getPayOffice)
            .filter(p -> p != null && !p.isBlank())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }
}
