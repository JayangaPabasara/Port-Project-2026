package com.targetbonus.service;

import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.InquiryRepository;
import com.targetbonus.repository.VesselEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private VesselEntryRepository vesselEntryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private InquiryRepository inquiryRepository;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        long todayVessels = vesselEntryRepository.findByDateWorked(java.time.LocalDate.now()).size();
        stats.put("todayVesselEntries", todayVessels);
        long totalEmployees = employeeRepository.count();
        stats.put("totalEmployees", totalEmployees);
        long openInquiries = inquiryRepository.countByStatus("OPEN");
        stats.put("openInquiries", openInquiries);
        stats.put("totalBonusPaid", 0);
        stats.put("totalBonusPaidEmployees", 0);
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
