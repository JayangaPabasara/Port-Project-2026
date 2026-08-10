package com.targetbonus.service;

import com.targetbonus.model.Employee;
import com.targetbonus.model.ManpowerEntry;
import com.targetbonus.model.NonLabourBonusPayment;
import com.targetbonus.model.NonLabourEntry;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.ManpowerEntryRepository;
import com.targetbonus.repository.NonLabourBonusPaymentRepository;
import com.targetbonus.repository.NonLabourEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NonLabourEntryService {

    @Autowired
    private NonLabourEntryRepository nonLabourEntryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private NonLabourBonusPaymentRepository bonusPaymentRepository;

    @Autowired
    private BonusRateSettingsService bonusRateSettingsService;

    @Autowired
    private ManpowerEntryRepository manpowerEntryRepository;

    public NonLabourEntry create(Integer empNo, LocalDate workDate, String shift, String vesselNo,
                                  BigDecimal firstSlab, BigDecimal secondSlab,
                                  String createdBy) {
        if (!employeeRepository.existsById(empNo)) {
            throw new IllegalArgumentException("Employee not found: " + empNo);
        }

        String shiftValue = (shift == null || shift.isBlank()) ? "D" : shift;

        List<NonLabourEntry> existing = nonLabourEntryRepository.findByEmpNoAndWorkDate(empNo, workDate);
        validateShiftExclusivity(existing, shiftValue, empNo, workDate);
        validateNotAlreadyLabour(empNo, workDate, shiftValue);

        NonLabourEntry entry = new NonLabourEntry();
        entry.setEmpNo(empNo);
        entry.setWorkDate(workDate);
        entry.setShift(shiftValue);
        entry.setVesselNo(vesselNo);
        entry.setFirstSlab(firstSlab);
        entry.setSecondSlab(secondSlab);
        entry.setCreatedBy(createdBy);
        entry.setBonusAmount(firstSlab.multiply(bonusRateSettingsService.getSlab1Rate())
            .add(secondSlab.multiply(bonusRateSettingsService.getSlab2Rate()))
            .setScale(2, RoundingMode.HALF_UP));
        return nonLabourEntryRepository.save(entry);
    }

    public NonLabourEntry update(Long id, Integer empNo, LocalDate workDate, String shift,
                                  BigDecimal firstSlab, BigDecimal secondSlab) {
        NonLabourEntry e = nonLabourEntryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Entry not found: " + id));
        if ("P".equals(e.getProcessedFlag())) {
            throw new IllegalArgumentException("Cannot edit a processed entry.");
        }

        // empNo/workDate/shift are optional here — callers that only edit slab
        // values (e.g. the Non-Labour Payment page) omit them, so fall back to
        // the entry's current values rather than nulling out the business key.
        Integer targetEmpNo = empNo != null ? empNo : e.getEmpNo();
        LocalDate targetWorkDate = workDate != null ? workDate : e.getWorkDate();
        String targetShift = (shift == null || shift.isBlank()) ? e.getShift() : shift;

        if (!employeeRepository.existsById(targetEmpNo)) {
            throw new IllegalArgumentException("Employee not found: " + targetEmpNo);
        }

        List<NonLabourEntry> existing =
            nonLabourEntryRepository.findByEmpNoAndWorkDateAndIdNot(targetEmpNo, targetWorkDate, id);
        validateShiftExclusivity(existing, targetShift, targetEmpNo, targetWorkDate);
        validateNotAlreadyLabour(targetEmpNo, targetWorkDate, targetShift);

        // empNo/workDate feed the record's composite business key, but this
        // always targets the row by its primary key `id`, so changing them
        // here renames the key in place instead of creating a duplicate row.
        e.setEmpNo(targetEmpNo);
        e.setWorkDate(targetWorkDate);
        e.setShift(targetShift);
        e.setFirstSlab(firstSlab);
        e.setSecondSlab(secondSlab);
        e.setBonusAmount(firstSlab.multiply(bonusRateSettingsService.getSlab1Rate())
            .add(secondSlab.multiply(bonusRateSettingsService.getSlab2Rate()))
            .setScale(2, RoundingMode.HALF_UP));
        return nonLabourEntryRepository.save(e);
    }

    /**
     * Enforces the D/N/DN mutual-exclusion rule for a given (empNo, workDate):
     * a DN record and any D/N record can never coexist, and the same shift
     * can't be entered twice. `existing` must already exclude the row being
     * updated (if any).
     */
    private void validateShiftExclusivity(List<NonLabourEntry> existing, String incomingShift,
                                           Integer empNo, LocalDate workDate) {
        boolean hasDN = existing.stream().anyMatch(e -> "DN".equals(e.getShift()));
        if (hasDN) {
            throw new IllegalArgumentException(
                "This employee already has a Day & Night record on this date; a separate Day or Night record cannot be added.");
        }
        if ("DN".equals(incomingShift) && !existing.isEmpty()) {
            throw new IllegalArgumentException(
                "This employee already has a Day/Night record on this date; a Day & Night record cannot be added.");
        }
        boolean exactDuplicate = existing.stream().anyMatch(e -> incomingShift.equals(e.getShift()));
        if (exactDuplicate) {
            throw new IllegalArgumentException(
                "A record for employee " + empNo + " on " + workDate + " already exists.");
        }
    }

    /**
     * Cross-type check: an employee cannot be recorded as LABOUR (manpower_entries)
     * and NON-LABOUR for the same empNo + work date with an overlapping shift.
     * 'DN' overlaps with everything since it covers both Day and Night.
     */
    private void validateNotAlreadyLabour(Integer empNo, LocalDate workDate, String incomingShift) {
        List<ManpowerEntry> labourRows = manpowerEntryRepository
            .findByEmpNoAndDateWorked(empNo, workDate);
        boolean clash = labourRows.stream()
            .anyMatch(m -> shiftsOverlap(m.getShift(), incomingShift));
        if (clash) {
            throw new IllegalArgumentException(
                "Employee " + empNo + " is already recorded as LABOUR on " + workDate +
                " for this shift; the same person cannot also be non-labour on the same " +
                "date and shift.");
        }
    }

    private boolean shiftsOverlap(String a, String b) {
        if (a == null || b == null) return false;
        return a.equals(b) || "DN".equals(a) || "DN".equals(b);
    }

    public void delete(Long id) {
        NonLabourEntry e = nonLabourEntryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Entry not found: " + id));
        if ("P".equals(e.getProcessedFlag())) {
            throw new IllegalArgumentException("Cannot delete a processed entry.");
        }
        nonLabourEntryRepository.deleteById(id);
    }

    public List<NonLabourEntry> getByMonthAndYear(int month, int year) {
        return nonLabourEntryRepository.findByMonthAndYear(month, year);
    }

    public List<NonLabourEntry> getByEmployee(Integer empNo) {
        return nonLabourEntryRepository.findByEmpNoOrderByWorkDateDesc(empNo);
    }

    /**
     * Calculates bonus for ALL employees with unprocessed non-labour entries in
     * the given month/year, saves one summary row per employee, and marks each
     * processed non_labour_entry with processedFlag = "P".
     *
     * DUPLICATE PREVENTION:
     *   - If non_labour_bonus_payments already has records for this month+year,
     *     throws IllegalStateException with the original calculation date.
     *   - Individual entries already marked 'P' are automatically skipped.
     */
    @Transactional
    public List<NonLabourBonusPayment> calculateAndSaveForMonth(
            int month, int year, String calculatedBy) {

        if (bonusPaymentRepository.existsByPaymentMonthAndPaymentYear(month, year)) {
            NonLabourBonusPayment existing =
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

        List<NonLabourEntry> unprocessed =
            nonLabourEntryRepository.findUnprocessedByMonthAndYear(month, year);

        if (unprocessed.isEmpty()) {
            throw new IllegalStateException(
                "No unprocessed non-labour entries found for " + getMonthName(month) + " " + year +
                ". Either no data was entered or all entries are already processed.");
        }

        Map<Integer, List<NonLabourEntry>> byEmp = unprocessed.stream()
            .collect(Collectors.groupingBy(NonLabourEntry::getEmpNo));

        List<NonLabourBonusPayment> savedPayments = new ArrayList<>();

        BigDecimal rate1 = bonusRateSettingsService.getSlab1Rate();
        BigDecimal rate2 = bonusRateSettingsService.getSlab2Rate();

        for (Map.Entry<Integer, List<NonLabourEntry>> group : byEmp.entrySet()) {
            Integer empNo = group.getKey();
            List<NonLabourEntry> entries = group.getValue();

            Optional<Employee> empOpt = employeeRepository.findById(empNo);
            String empName = empOpt.map(Employee::getName).orElse("Unknown");
            String empPayOffice = empOpt.map(Employee::getPayOffice).orElse("");
            String serviceToken = empOpt.map(Employee::getServiceToken).orElse("");

            BigDecimal sumFirst = entries.stream()
                .map(NonLabourEntry::getFirstSlab)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sumSecond = entries.stream()
                .map(NonLabourEntry::getSecondSlab)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal slab1 = sumFirst.multiply(rate1)
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal slab2 = sumSecond.multiply(rate2)
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal grandTotal = slab1.add(slab2).setScale(2, RoundingMode.HALF_UP);

            NonLabourBonusPayment payment = new NonLabourBonusPayment();
            payment.setEmpNo(empNo);
            payment.setEmpName(empName);
            payment.setPayOffice(empPayOffice);
            payment.setServiceToken(serviceToken);
            payment.setPaymentMonth(month);
            payment.setPaymentYear(year);
            payment.setSumFirstSlab(sumFirst.setScale(2, RoundingMode.HALF_UP));
            payment.setSumSecondSlab(sumSecond.setScale(2, RoundingMode.HALF_UP));
            payment.setSlab1Bonus(slab1);
            payment.setSlab2Bonus(slab2);
            payment.setGrandTotal(grandTotal);
            payment.setEntryCount(entries.size());
            payment.setCalculatedBy(calculatedBy);
            payment.setStatus("CALCULATED");
            savedPayments.add(bonusPaymentRepository.save(payment));

            for (NonLabourEntry e : entries) {
                e.setProcessedFlag("P");
                e.setProcessedMonth(month);
                e.setProcessedYear(year);
                nonLabourEntryRepository.save(e);
            }
        }

        return savedPayments;
    }

    /**
     * Resets a month's calculation: deletes saved payment records and
     * un-marks the processed non_labour_entries so they can be recalculated.
     * Only callable by ADMIN role (enforced at the controller layer).
     */
    @Transactional
    public void resetMonthlyCalculation(int month, int year) {
        List<NonLabourBonusPayment> payments =
            bonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);

        for (NonLabourBonusPayment payment : payments) {
            if (payment.getEmpNo() != null) {
                List<NonLabourEntry> entries = nonLabourEntryRepository
                    .findByEmpNoAndProcessedMonthAndProcessedYear(
                        payment.getEmpNo(), month, year);
                for (NonLabourEntry e : entries) {
                    e.setProcessedFlag(null);
                    e.setProcessedMonth(null);
                    e.setProcessedYear(null);
                    nonLabourEntryRepository.save(e);
                }
            }
            bonusPaymentRepository.delete(payment);
        }
    }

    /**
     * Returns saved (already calculated) bonus results for a month.
     * Used by the frontend to display stored results instead of recalculating.
     */
    public List<NonLabourBonusPayment> getSavedBonusResults(int month, int year) {
        return bonusPaymentRepository.findByPaymentMonthAndPaymentYear(month, year);
    }

    private String getMonthName(int month) {
        return java.time.Month.of(month)
            .getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
