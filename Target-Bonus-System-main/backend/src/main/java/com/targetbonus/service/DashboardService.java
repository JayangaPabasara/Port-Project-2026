package com.targetbonus.service;

import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.InquiryRepository;
import com.targetbonus.repository.LabourBonusPaymentRepository;
import com.targetbonus.repository.NonLabourBonusPaymentRepository;
import com.targetbonus.repository.VesselEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class DashboardService {

    @Autowired
    private VesselEntryRepository vesselEntryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private InquiryRepository inquiryRepository;

    @Autowired
    private LabourBonusPaymentRepository labourBonusPaymentRepository;

    @Autowired
    private NonLabourBonusPaymentRepository nonLabourBonusPaymentRepository;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        // 1. Today's vessel entries — count by created_at (entry date, not work date)
        java.time.LocalDate today = java.time.LocalDate.now();
        long todayVessels = vesselEntryRepository.countByCreatedAtDate(today);
        stats.put("todayVesselEntries", todayVessels);

        // 2. Total employees in system
        long totalEmployees = employeeRepository.count();
        stats.put("totalEmployees", totalEmployees);

        // 3. Total bonus paid = SUM of grand_total from BOTH bonus payment tables
        BigDecimal labourTotal = labourBonusPaymentRepository.sumGrandTotal();
        BigDecimal nlTotal = nonLabourBonusPaymentRepository.sumGrandTotal();
        BigDecimal totalBonus = (labourTotal != null ? labourTotal : BigDecimal.ZERO)
            .add(nlTotal != null ? nlTotal : BigDecimal.ZERO);
        stats.put("totalBonusPaid", totalBonus);

        // 4. Total distinct employees who received any bonus payment
        Set<Integer> paidEmpNos = new HashSet<>();
        paidEmpNos.addAll(labourBonusPaymentRepository.findDistinctEmpNos());
        paidEmpNos.addAll(nonLabourBonusPaymentRepository.findDistinctEmpNos());
        stats.put("totalBonusPaidEmployees", paidEmpNos.size());

        // 5. Open inquiries count
        long openInquiries = inquiryRepository.countByStatus("OPEN");
        stats.put("openInquiries", openInquiries);

        return stats;
    }

    public List<Map<String, Object>> getMonthlyVesselCounts() {
        List<Map<String, Object>> result = new ArrayList<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            java.time.LocalDate month = today.minusMonths(i);
            java.time.LocalDate start = month.withDayOfMonth(1);
            java.time.LocalDate end = month.withDayOfMonth(month.lengthOfMonth());
            long count = vesselEntryRepository.findByDateWorkedBetween(start, end).size();
            Map<String, Object> m = new HashMap<>();
            m.put("month", month.getMonth().getDisplayName(
                java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH));
            m.put("count", count);
            result.add(m);
        }
        return result;
    }

    public List<Map<String, Object>> getDailyVesselCountsThisMonth() {
        List<Map<String, Object>> result = new ArrayList<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate start = today.withDayOfMonth(1);
        for (java.time.LocalDate d = start; !d.isAfter(today); d = d.plusDays(1)) {
            long count = vesselEntryRepository.findByDateWorked(d).size();
            Map<String, Object> m = new HashMap<>();
            m.put("day", d.getDayOfMonth());
            m.put("date", d.toString());
            m.put("count", count);
            result.add(m);
        }
        return result;
    }
}
