package com.targetbonus.service;

import com.targetbonus.model.Employee;
import com.targetbonus.model.LabourBonusPayment;
import com.targetbonus.model.LabourBonusPaymentDetail;
import com.targetbonus.model.ManpowerEntry;
import com.targetbonus.model.VesselEntry;
import com.targetbonus.payload.response.LabourPaymentResult;
import com.targetbonus.payload.response.LabourShiftRow;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.LabourBonusPaymentDetailRepository;
import com.targetbonus.repository.LabourBonusPaymentRepository;
import com.targetbonus.repository.ManpowerEntryRepository;
import com.targetbonus.repository.VesselEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LabourPaymentService {

    @Autowired
    private ManpowerEntryRepository manpowerEntryRepository;
    @Autowired
    private VesselEntryRepository vesselEntryRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private LabourBonusPaymentRepository bonusPaymentRepository;
    @Autowired
    private LabourBonusPaymentDetailRepository bonusDetailRepository;
    @Autowired
    private BonusRateSettingsService bonusRateSettingsService;

    private static final Map<String, BigDecimal> TARGET_RATES = Map.ofEntries(
            Map.entry("1", new BigDecimal("11")),
            Map.entry("2", new BigDecimal("11")),
            Map.entry("3", new BigDecimal("6")),
            Map.entry("4", new BigDecimal("5.5")),
            Map.entry("5", new BigDecimal("7")),
            Map.entry("6", new BigDecimal("5.5")),
            Map.entry("7", new BigDecimal("5.5")),
            Map.entry("51", new BigDecimal("7")),
            Map.entry("52", new BigDecimal("7")));

    private static final Map<String, Integer> THRESHOLDS = Map.ofEntries(
            Map.entry("1", 24), Map.entry("2", 24), Map.entry("3", 20),
            Map.entry("4", 20), Map.entry("5", 16), Map.entry("6", 20),
            Map.entry("7", 84), Map.entry("51", 64), Map.entry("52", 8));

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter KEY_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public List<LabourShiftRow> getShiftsForDisplay(int month, int year,
            Integer empNo, String name, String payOffice) {

        List<ManpowerEntry> entries = (empNo != null)
                ? manpowerEntryRepository.findByEmpNoAndMonthAndYear(empNo, month, year)
                : manpowerEntryRepository.findByMonthAndYear(month, year);

        List<LabourShiftRow> rows = new ArrayList<>();
        for (ManpowerEntry mp : entries) {
            Optional<VesselEntry> veOpt = vesselEntryRepository
                    .findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
                            mp.getVesselNo(), mp.getGangHatchNo(),
                            mp.getDateWorked(), mp.getShift(),
                            mp.getShiftLetter() != null ? mp.getShiftLetter() : "A");

            if (veOpt.isEmpty())
                continue;
            VesselEntry ve = veOpt.get();

            Optional<Employee> empOpt = employeeRepository.findById(mp.getEmpNo());
            String empName = empOpt.map(Employee::getName).orElse("Unknown");
            String empPayOffice = empOpt.map(Employee::getPayOffice).orElse("");

            if (name != null && !name.isBlank()
                    && !empName.toLowerCase().contains(name.toLowerCase()))
                continue;
            if (payOffice != null && !payOffice.isBlank()
                    && !payOffice.equalsIgnoreCase(empPayOffice))
                continue;

            rows.add(buildRow(mp, ve, empName, empPayOffice));
        }

        return rows;
    }

    public LabourPaymentResult calculateForEmployee(Integer empNo, int month, int year) {
        List<ManpowerEntry> entries = manpowerEntryRepository.findByEmpNoAndMonthAndYear(empNo, month, year);

        Optional<Employee> empOpt = employeeRepository.findById(empNo);
        String empName = empOpt.map(Employee::getName).orElse("Unknown");
        String empPayOffice = empOpt.map(Employee::getPayOffice).orElse("");

        BigDecimal sumFirst = BigDecimal.ZERO;
        BigDecimal sumSecond = BigDecimal.ZERO;
        List<LabourShiftRow> rows = new ArrayList<>();

        for (ManpowerEntry mp : entries) {
            Optional<VesselEntry> veOpt = vesselEntryRepository
                    .findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
                            mp.getVesselNo(), mp.getGangHatchNo(),
                            mp.getDateWorked(), mp.getShift(),
                            mp.getShiftLetter() != null ? mp.getShiftLetter() : "A");
            if (veOpt.isEmpty())
                continue;

            LabourShiftRow row = buildRow(mp, veOpt.get(), empName, empPayOffice);
            rows.add(row);

            sumFirst = sumFirst.add(row.getFirst() != null ? row.getFirst() : BigDecimal.ZERO);
            sumSecond = sumSecond.add(row.getSecond() != null ? row.getSecond() : BigDecimal.ZERO);
        }

        BigDecimal rate1 = bonusRateSettingsService.getSlab1Rate();
        BigDecimal rate2 = bonusRateSettingsService.getSlab2Rate();
        BigDecimal slab1 = sumFirst.multiply(rate1);
        BigDecimal slab2 = sumSecond.multiply(rate2);
        BigDecimal grand = slab1.add(slab2).setScale(2, RoundingMode.HALF_UP);

        LabourPaymentResult result = new LabourPaymentResult();
        result.setEmpNo(empNo);
        result.setEmployeeName(empName);
        result.setPayOffice(empPayOffice);
        result.setMonth(month);
        result.setYear(year);
        result.setShifts(rows);
        result.setSumFirst(sumFirst.setScale(2, RoundingMode.HALF_UP));
        result.setSumSecond(sumSecond.setScale(2, RoundingMode.HALF_UP));
        result.setSlab1Bonus(slab1.setScale(2, RoundingMode.HALF_UP));
        result.setSlab2Bonus(slab2.setScale(2, RoundingMode.HALF_UP));
        result.setGrandTotal(grand);
        return result;
    }

    public List<LabourPaymentResult> calculateAllForMonth(int month, int year) {
        List<Integer> empNos = manpowerEntryRepository.findDistinctEmpNosByMonthAndYear(month, year);

        return empNos.stream()
                .map(en -> calculateForEmployee(en, month, year))
                .collect(Collectors.toList());
    }

    private LabourShiftRow buildRow(ManpowerEntry mp, VesselEntry ve,
            String empName, String empPayOffice) {
        LabourShiftRow row = new LabourShiftRow();

        row.setEmpNo(mp.getEmpNo());
        row.setEmployeeName(empName);
        row.setPayOffice(empPayOffice);
        row.setProcessedFlag(mp.getProcessedFlag());
        row.setProcessedMonth(mp.getProcessedMonth());
        row.setProcessedYear(mp.getProcessedYear());

        row.setVesselNo(ve.getVesselNo());
        row.setGangHatchNo(ve.getGangHatchNo());
        row.setDateWorked(ve.getDateWorked());
        row.setShift(ve.getShift());
        row.setShiftLetter(ve.getShiftLetter() != null ? ve.getShiftLetter() : "A");

        if (ve.getVesselNo() != null && ve.getGangHatchNo() != null
                && ve.getDateWorked() != null && ve.getShift() != null) {
            String letter = ve.getShiftLetter() != null ? ve.getShiftLetter() : "A";
            row.setVesselKey(ve.getVesselNo() + " " + ve.getGangHatchNo() + " "
                    + ve.getDateWorked().format(KEY_DATE_FMT) + letter + ve.getShift());
        }

        row.setStartTime(ve.getActualStartTime() != null
                ? ve.getActualStartTime().format(TIME_FMT)
                : null);
        row.setStopTime(ve.getActualStopTime() != null
                ? ve.getActualStopTime().format(TIME_FMT)
                : null);
        row.setDetention(ve.getDetention());
        row.setCargoCode(ve.getCargoCode() != null ? String.valueOf(ve.getCargoCode()) : null);
        row.setCargoDetails(ve.getCargoDetails());
        row.setTonnage(ve.getTonnage());

        if (ve.getActualStartTime() == null || ve.getActualStopTime() == null
                || ve.getTonnage() == null || ve.getCargoCode() == null) {
            row.setFirst(BigDecimal.ZERO);
            row.setSecond(BigDecimal.ZERO);
            return row;
        }

        int startHHMM = ve.getActualStartTime().getHour() * 100
                + ve.getActualStartTime().getMinute();
        int stopHHMM = ve.getActualStopTime().getHour() * 100
                + ve.getActualStopTime().getMinute();

        int detentionMinutes = 0;
        if (ve.getDetention() != null && ve.getDetention() > 0) {
            detentionMinutes = (ve.getDetention() / 100) * 60 + (ve.getDetention() % 100);
        }

        String cargoCodeStr = String.valueOf(ve.getCargoCode());

        BigDecimal totalTime = calculateTotalTime(
                startHHMM, stopHHMM, detentionMinutes, ve.getDateWorked());
        row.setTotalTime(totalTime);

        BigDecimal actualRaw = ve.getTonnage()
                .multiply(new BigDecimal("60"))
                .divide(totalTime, 10, RoundingMode.HALF_UP);
        BigDecimal actual = actualRaw.setScale(0, RoundingMode.HALF_UP);
        row.setActual(actual);

        BigDecimal target = TARGET_RATES.getOrDefault(cargoCodeStr, new BigDecimal("11"));
        row.setTarget(target);

        if (actual.compareTo(target) > 0) {
            BigDecimal targetMins = target.multiply(totalTime)
                    .divide(new BigDecimal("60"), 10, RoundingMode.HALF_UP);
            BigDecimal actualMins = actual.multiply(totalTime)
                    .divide(new BigDecimal("60"), 10, RoundingMode.HALF_UP);

            BigDecimal thresholdBD = new BigDecimal(
                    THRESHOLDS.getOrDefault(cargoCodeStr, 24));

            BigDecimal first, second;
            if (actualMins.compareTo(targetMins.add(thresholdBD)) > 0) {
                second = actualMins.subtract(targetMins.add(thresholdBD));
                first = thresholdBD;
            } else {
                second = BigDecimal.ZERO;
                first = actualMins.subtract(targetMins);
            }
            row.setFirst(first);
            row.setSecond(second);
        } else {
            row.setFirst(BigDecimal.ZERO);
            row.setSecond(BigDecimal.ZERO);
        }

        return row;
    }

    private BigDecimal calculateTotalTime(int startHHMM, int stopHHMM,
            int detentionMinutes, LocalDate workDate) {
        int startMins = (startHHMM / 100) * 60 + (startHHMM % 100);
        int stopMins = (stopHHMM / 100) * 60 + (stopHHMM % 100);

        int rawMinutes;
        if (startHHMM > stopHHMM) {
            rawMinutes = (stopMins + 1440) - startMins - detentionMinutes;
        } else {
            rawMinutes = stopMins - startMins - detentionMinutes;
        }

        int dayTypeMins = workDate.getDayOfWeek() == DayOfWeek.SUNDAY ? 60 : 30;
        return new BigDecimal(rawMinutes - dayTypeMins);
    }

    /**
     * Calculates bonus for ALL employees with unprocessed shifts in the given
     * month/year, saves results to DB, and marks each processed manpower_entry
     * with processedFlag = "P".
     *
     * DUPLICATE PREVENTION:
     *   - If labour_bonus_payments already has records for this month+year,
     *     throws IllegalStateException with the original calculation date.
     *   - Individual shifts already marked 'P' are automatically skipped.
     *
     * @param month        1-12
     * @param year         e.g. 2026
     * @param calculatedBy username of the user who triggered this
     * @return list of saved LabourBonusPayment records
     */
    @Transactional
    public List<LabourBonusPayment> calculateAndSaveForMonth(
            int month, int year, String calculatedBy) {

        // ── DUPLICATE MONTH CHECK ──────────────────────────────────────────
        if (bonusPaymentRepository.existsByPaymentMonthAndPaymentYear(month, year)) {
            LabourBonusPayment existing =
                bonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year)
                    .stream().findFirst().orElse(null);
            String when = existing != null && existing.getCalculatedAt() != null
                ? existing.getCalculatedAt().toString() : "unknown time";
            throw new IllegalStateException(
                "Bonus for " + getMonthName(month) + " " + year +
                " was already calculated on " + when +
                " by " + (existing != null ? existing.getCalculatedBy() : "unknown") +
                ". Use Reset to recalculate.");
        }

        // ── FIND ALL EMPLOYEES WITH UNPROCESSED SHIFTS THIS MONTH ──────────
        List<Integer> empNos =
            manpowerEntryRepository.findDistinctUnprocessedEmpNosByMonthAndYear(month, year);

        if (empNos.isEmpty()) {
            throw new IllegalStateException(
                "No unprocessed shifts found for " + getMonthName(month) + " " + year +
                ". Either no data was entered or all shifts are already processed.");
        }

        List<LabourBonusPayment> savedPayments = new ArrayList<>();

        BigDecimal rate1 = bonusRateSettingsService.getSlab1Rate();
        BigDecimal rate2 = bonusRateSettingsService.getSlab2Rate();

        for (Integer empNo : empNos) {
            // Get only UNPROCESSED manpower entries for this employee this month
            List<ManpowerEntry> entries =
                manpowerEntryRepository.findByEmpNoAndProcessedFlagIsNullAndMonthAndYear(
                    empNo, month, year);

            if (entries.isEmpty()) continue;

            Optional<Employee> empOpt = employeeRepository.findById(empNo);
            String empName = empOpt.map(Employee::getName).orElse("Unknown");
            String empPayOffice = empOpt.map(Employee::getPayOffice).orElse("");

            // ── CALCULATE using the existing buildRow() logic ───────────────
            List<LabourShiftRow> rows = new ArrayList<>();
            List<Long> processedEntryIds = new ArrayList<>();

            for (ManpowerEntry mp : entries) {
                Optional<VesselEntry> veOpt =
                    vesselEntryRepository.findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
                        mp.getVesselNo(), mp.getGangHatchNo(),
                        mp.getDateWorked(), mp.getShift(),
                        mp.getShiftLetter() != null ? mp.getShiftLetter() : "A");

                if (veOpt.isEmpty()) continue;

                LabourShiftRow row = buildRow(mp, veOpt.get(), empName, empPayOffice);
                rows.add(row);
                processedEntryIds.add(mp.getId());
            }

            if (rows.isEmpty()) continue;

            // ── AGGREGATE ────────────────────────────────────────────────────
            BigDecimal sumFirst = rows.stream()
                .map(LabourShiftRow::getFirst)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sumSecond = rows.stream()
                .map(LabourShiftRow::getSecond)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal slab1 = sumFirst.multiply(rate1)
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal slab2 = sumSecond.multiply(rate2)
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal grandTotal = slab1.add(slab2)
                .setScale(2, RoundingMode.HALF_UP);

            // ── SAVE PAYMENT HEADER ─────────────────────────────────────────
            LabourBonusPayment payment = new LabourBonusPayment();
            payment.setEmpNo(empNo);
            payment.setEmpName(empName);
            payment.setPayOffice(empPayOffice);
            payment.setPaymentMonth(month);
            payment.setPaymentYear(year);
            payment.setSumFirst(sumFirst);
            payment.setSumSecond(sumSecond);
            payment.setSlab1Bonus(slab1);
            payment.setSlab2Bonus(slab2);
            payment.setGrandTotal(grandTotal);
            payment.setShiftCount(rows.size());
            payment.setCalculatedBy(calculatedBy);
            payment.setStatus("CALCULATED");
            LabourBonusPayment saved = bonusPaymentRepository.save(payment);
            savedPayments.add(saved);

            // ── SAVE PAYMENT DETAILS (one row per shift) ────────────────────
            for (int i = 0; i < rows.size(); i++) {
                LabourShiftRow row = rows.get(i);

                LabourBonusPaymentDetail detail = new LabourBonusPaymentDetail();
                detail.setPaymentId(saved.getId());
                detail.setManpowerEntryId(processedEntryIds.get(i));
                detail.setVesselKey(row.getVesselKey());
                detail.setDateWorked(row.getDateWorked());
                detail.setShift(row.getShift());
                detail.setCargoCode(row.getCargoCode() != null
                    ? Integer.parseInt(row.getCargoCode()) : null);
                detail.setTonnage(row.getTonnage());
                detail.setTotalTime(row.getTotalTime());
                detail.setTargetRate(row.getTarget());
                detail.setActualRate(row.getActual());
                detail.setFirstVal(row.getFirst());
                detail.setSecondVal(row.getSecond());
                bonusDetailRepository.save(detail);
            }

            // ── MARK MANPOWER ENTRIES AS PROCESSED ──────────────────────────
            LocalDateTime now = LocalDateTime.now();
            for (Long entryId : processedEntryIds) {
                manpowerEntryRepository.findById(entryId).ifPresent(mp -> {
                    mp.setProcessedFlag("P");
                    mp.setProcessedMonth(month);
                    mp.setProcessedYear(year);
                    mp.setProcessedAt(now);
                    manpowerEntryRepository.save(mp);
                });
            }
        }

        return savedPayments;
    }

    /**
     * Resets a month's calculation: deletes saved payment records and
     * un-marks the processed manpower_entries so they can be recalculated.
     * Only callable by ADMIN role (enforced at the controller layer).
     */
    @Transactional
    public void resetMonthlyCalculation(int month, int year) {
        List<LabourBonusPayment> payments =
            bonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);

        for (LabourBonusPayment payment : payments) {
            // Delete shift details
            bonusDetailRepository.deleteAll(
                bonusDetailRepository.findByPaymentId(payment.getId()));

            // Un-mark the manpower entries for this payment
            if (payment.getEmpNo() != null) {
                List<ManpowerEntry> entries = manpowerEntryRepository
                    .findByEmpNoAndProcessedMonthAndProcessedYear(
                        payment.getEmpNo(), month, year);
                for (ManpowerEntry mp : entries) {
                    mp.setProcessedFlag(null);
                    mp.setProcessedMonth(null);
                    mp.setProcessedYear(null);
                    mp.setProcessedAt(null);
                    manpowerEntryRepository.save(mp);
                }
            }

            bonusPaymentRepository.delete(payment);
        }
    }

    /**
     * Returns saved (already calculated) bonus results for a month.
     * Used by the frontend to display stored results instead of recalculating.
     */
    public List<LabourBonusPayment> getSavedBonusResults(int month, int year) {
        return bonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);
    }

    public List<LabourBonusPaymentDetail> getPaymentDetails(Long paymentId) {
        return bonusDetailRepository.findByPaymentId(paymentId);
    }

    private String getMonthName(int month) {
        return java.time.Month.of(month)
            .getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
