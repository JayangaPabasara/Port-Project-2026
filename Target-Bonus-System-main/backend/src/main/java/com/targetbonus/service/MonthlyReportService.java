package com.targetbonus.service;

import com.targetbonus.model.Employee;
import com.targetbonus.model.LabourBonusPayment;
import com.targetbonus.model.NonLabourBonusPayment;
import com.targetbonus.payload.response.MonthlyReportRow;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.LabourBonusPaymentRepository;
import com.targetbonus.repository.NonLabourBonusPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class MonthlyReportService {

    @Autowired
    private LabourBonusPaymentRepository labourBonusPaymentRepository;

    @Autowired
    private NonLabourBonusPaymentRepository nonLabourBonusPaymentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Returns report rows for the Labour final payment report, combining
     * labour_bonus_payments and non_labour_bonus_payments into a single list.
     * Sorted by empNo ascending (same order as the original SLPA paper report).
     *
     * @param month     1–12
     * @param year      e.g. 2026
     * @param payOffice filter by pay office, or null/"ALL" for all offices
     */
    public List<MonthlyReportRow> getLabourReport(int month, int year, String payOffice) {
        // Keyed by empNo so an employee appearing in both sources (shouldn't
        // happen normally) collapses to a single row, keeping the higher amount.
        Map<Integer, MonthlyReportRow> rowsByEmpNo = new TreeMap<>();

        // ── 1. Labour employees from labour_bonus_payments ──────────────────
        List<LabourBonusPayment> labourPayments =
            labourBonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);

        for (LabourBonusPayment p : labourPayments) {
            if (payOffice != null && !payOffice.isBlank()
                    && !"ALL".equalsIgnoreCase(payOffice)
                    && !payOffice.equalsIgnoreCase(p.getPayOffice())) continue;

            String serviceNo = employeeRepository.findById(p.getEmpNo())
                .map(Employee::getServiceToken).orElse("");

            addRow(rowsByEmpNo, new MonthlyReportRow(
                p.getEmpNo(),
                serviceNo != null ? serviceNo : "",
                p.getGrandTotal(),
                p.getEmpName() != null ? p.getEmpName().toUpperCase() : "",
                p.getPayOffice()
            ));
        }

        // ── 2. Non-Labour employees from non_labour_bonus_payments ──────────
        List<NonLabourBonusPayment> nlPayments =
            nonLabourBonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);

        for (NonLabourBonusPayment p : nlPayments) {
            if (payOffice != null && !payOffice.isBlank()
                    && !"ALL".equalsIgnoreCase(payOffice)
                    && !payOffice.equalsIgnoreCase(p.getPayOffice())) continue;

            addRow(rowsByEmpNo, new MonthlyReportRow(
                p.getEmpNo(),
                p.getServiceToken() != null ? p.getServiceToken() : "",
                p.getGrandTotal(),
                p.getEmpName() != null ? p.getEmpName().toUpperCase() : "",
                p.getPayOffice()
            ));
        }

        return new ArrayList<>(rowsByEmpNo.values());
    }

    /** Keeps the higher-amount row if the same empNo is already present. */
    private void addRow(Map<Integer, MonthlyReportRow> rowsByEmpNo, MonthlyReportRow row) {
        MonthlyReportRow existing = rowsByEmpNo.get(row.getEmpNo());
        if (existing == null || (row.getAmount() != null
                && (existing.getAmount() == null
                    || row.getAmount().compareTo(existing.getAmount()) > 0))) {
            rowsByEmpNo.put(row.getEmpNo(), row);
        }
    }

    /** Returns a distinct sorted list of pay offices that have payments for the given month/year. */
    public List<String> getAvailablePayOffices(int month, int year) {
        java.util.Set<String> offices = new LinkedHashSet<>();

        labourBonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year)
            .stream()
            .map(LabourBonusPayment::getPayOffice)
            .filter(p -> p != null && !p.isBlank())
            .forEach(offices::add);

        nonLabourBonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year)
            .stream()
            .map(NonLabourBonusPayment::getPayOffice)
            .filter(p -> p != null && !p.isBlank())
            .forEach(offices::add);

        return offices.stream().sorted().collect(Collectors.toList());
    }
}
