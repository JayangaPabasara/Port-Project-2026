package com.targetbonus.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.targetbonus.model.BonusRecord;
import com.targetbonus.payload.request.BonusRecordRequest;
import com.targetbonus.payload.response.MonthlyBonusReportResponse;
import com.targetbonus.repository.BonusRecordRepository;

@Service
public class BonusRecordService {

    @Autowired
    private BonusRecordRepository bonusRecordRepository;

    @Value("${bonus.slab.s1.rate:10}")
    private BigDecimal slab1Rate;

    @Value("${bonus.slab.s2.rate:15}")
    private BigDecimal slab2Rate;

    @Value("${bonus.slab.s2.threshold-multiplier:1.20}")
    private BigDecimal slab2ThresholdMultiplier;

    public BonusRecord saveDailyRecord(BonusRecordRequest request) {
        validateCutoffDate(request.getWorkDate());
        BonusRecord record = new BonusRecord();
        applyRequest(record, request);
        record.setCalculatedBonus(calculateBonus(request.getTarget8Hrs(), request.getActualTonnage(), request.getExcessMins()));
        return bonusRecordRepository.save(record);
    }

    public List<BonusRecord> saveBatchRecords(List<BonusRecordRequest> requests) {
        List<BonusRecord> records = new java.util.ArrayList<>();
        for (BonusRecordRequest request : requests) {
            validateCutoffDate(request.getWorkDate());
            BonusRecord record = new BonusRecord();
            applyRequest(record, request);
            record.setCalculatedBonus(calculateBonus(request.getTarget8Hrs(), request.getActualTonnage(), request.getExcessMins()));
            records.add(record);
        }
        return bonusRecordRepository.saveAll(records);
    }

    public BonusRecord updateRecord(Long id, BonusRecordRequest request) {
        BonusRecord existing = bonusRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bonus record not found: " + id));
        validateCutoffDate(request.getWorkDate());
        applyRequest(existing, request);
        existing.setCalculatedBonus(calculateBonus(request.getTarget8Hrs(), request.getActualTonnage(), request.getExcessMins()));
        return bonusRecordRepository.save(existing);
    }

    public List<BonusRecord> findAll() {
        return bonusRecordRepository.findAll();
    }

    public java.util.Optional<BonusRecord> findById(Long id) {
        return bonusRecordRepository.findById(id);
    }

    public List<BonusRecord> findByEmployee(String employeeId) {
        return bonusRecordRepository.findByEmployeeId(employeeId);
    }

    public List<BonusRecord> findByMonth(int month, int year) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return bonusRecordRepository.findByWorkDateBetween(start, end);
    }

    public List<BonusRecord> findByEmployeeAndMonth(String employeeId, int month, int year) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return bonusRecordRepository.findByEmployeeIdAndWorkDateBetween(employeeId, start, end);
    }

    public void delete(Long id) {
        BonusRecord record = bonusRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bonus record not found: " + id));

        validateCutoffDate(record.getWorkDate());
        bonusRecordRepository.deleteById(id);
    }

    public MonthlyBonusReportResponse getMonthlyReport(String employeeId, int month, int year) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        BigDecimal total = bonusRecordRepository.sumBonusForEmployeeAndDateRange(employeeId, start, end);
        BigDecimal rounded = total == null ? BigDecimal.ZERO : total.setScale(2, RoundingMode.HALF_UP);
        return new MonthlyBonusReportResponse(employeeId, month, year, rounded);
    }

    private void applyRequest(BonusRecord record, BonusRecordRequest request) {
        record.setEmployeeId(request.getEmployeeId().trim());
        record.setWorkDate(request.getWorkDate());
        record.setTarget8Hrs(request.getTarget8Hrs());
        record.setActualTonnage(request.getActualTonnage());
        record.setExcessMins(request.getExcessMins());
    }

    private void validateCutoffDate(LocalDate workDate) {
        if (workDate == null) {
            throw new IllegalArgumentException("Work date is required");
        }
    }

    private boolean isSuperAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_SUPER_ADMIN".equals(auth.getAuthority())
                        || "SUPER_ADMIN".equals(auth.getAuthority()));
    }

    private BigDecimal calculateBonus(BigDecimal target8Hrs, BigDecimal actualTonnage, int excessMins) {
        BigDecimal perHour = target8Hrs.divide(BigDecimal.valueOf(8), 6, RoundingMode.HALF_UP);
        BigDecimal perMinute = perHour.divide(BigDecimal.valueOf(60), 6, RoundingMode.HALF_UP);
        BigDecimal requiredMinTon = perMinute.multiply(BigDecimal.valueOf(excessMins));
        BigDecimal thresholdTon = requiredMinTon.multiply(slab2ThresholdMultiplier);

        if (actualTonnage.compareTo(requiredMinTon) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal tier1Tonnage = actualTonnage.min(thresholdTon).subtract(requiredMinTon);
        if (tier1Tonnage.compareTo(BigDecimal.ZERO) < 0) {
            tier1Tonnage = BigDecimal.ZERO;
        }

        BigDecimal tier2Tonnage = actualTonnage.compareTo(thresholdTon) > 0
                ? actualTonnage.subtract(thresholdTon)
                : BigDecimal.ZERO;

        BigDecimal bonus = tier1Tonnage.multiply(slab1Rate).add(tier2Tonnage.multiply(slab2Rate));
        return bonus.setScale(2, RoundingMode.HALF_UP);
    }
}
