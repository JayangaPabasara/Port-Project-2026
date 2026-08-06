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

import java.math.BigDecimal;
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
     *
     * An employee who has BOTH a labour bonus and a non-labour bonus for the
     * same month/year appears as ONE row with the two grand totals SUMMED
     * (not just whichever is larger) — some employees work both labour and
     * non-labour shifts and must be paid the combined amount.
     *
     * Sorted by empNo ascending (same order as the original SLPA paper report).
     *
     * @param month     1–12
     * @param year      e.g. 2026
     * @param payOffice filter by pay office, or null/"ALL" for all offices
     */
    public List<MonthlyReportRow> getLabourReport(int month, int year, String payOffice) {
        // TreeMap keyed by empNo — also gives us the required ascending sort for free.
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

            addOrCombine(rowsByEmpNo, new MonthlyReportRow(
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

            addOrCombine(rowsByEmpNo, new MonthlyReportRow(
                p.getEmpNo(),
                p.getServiceToken() != null ? p.getServiceToken() : "",
                p.getGrandTotal(),
                p.getEmpName() != null ? p.getEmpName().toUpperCase() : "",
                p.getPayOffice()
            ));
        }

        return new ArrayList<>(rowsByEmpNo.values());
    }

    /**
     * If the employee already has a row (from the other bonus source),
     * add this amount to it instead of replacing it — that's how one
     * employee earning both labour and non-labour bonus ends up as a
     * single row with the combined total. Otherwise inserts a new row.
     */
    private void addOrCombine(Map<Integer, MonthlyReportRow> rowsByEmpNo, MonthlyReportRow row) {
        MonthlyReportRow existing = rowsByEmpNo.get(row.getEmpNo());
        if (existing == null) {
            rowsByEmpNo.put(row.getEmpNo(), row);
            return;
        }
        BigDecimal existingAmount = existing.getAmount() != null ? existing.getAmount() : BigDecimal.ZERO;
        BigDecimal addedAmount = row.getAmount() != null ? row.getAmount() : BigDecimal.ZERO;
        existing.setAmount(existingAmount.add(addedAmount));
        // Keep the service number/name/pay office already set on the first-seen row.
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
