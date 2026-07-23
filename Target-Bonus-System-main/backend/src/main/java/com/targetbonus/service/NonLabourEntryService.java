package com.targetbonus.service;

import com.targetbonus.model.NonLabourEntry;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.NonLabourEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class NonLabourEntryService {

    @Autowired
    private NonLabourEntryRepository nonLabourEntryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public NonLabourEntry create(Integer empNo, LocalDate workDate,
                                  BigDecimal firstSlab, BigDecimal secondSlab,
                                  String createdBy) {
        if (!employeeRepository.existsById(empNo)) {
            throw new IllegalArgumentException("Employee not found: " + empNo);
        }

        if (nonLabourEntryRepository.existsByEmpNoAndWorkDate(empNo, workDate)) {
            throw new IllegalArgumentException(
                "A record for employee " + empNo + " on " + workDate + " already exists.");
        }

        NonLabourEntry entry = new NonLabourEntry();
        entry.setEmpNo(empNo);
        entry.setWorkDate(workDate);
        entry.setFirstSlab(firstSlab);
        entry.setSecondSlab(secondSlab);
        entry.setCreatedBy(createdBy);
        return nonLabourEntryRepository.save(entry);
    }

    public NonLabourEntry update(Long id, BigDecimal firstSlab, BigDecimal secondSlab) {
        NonLabourEntry e = nonLabourEntryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Entry not found: " + id));
        if ("P".equals(e.getProcessedFlag())) {
            throw new IllegalArgumentException("Cannot edit a processed entry.");
        }
        e.setFirstSlab(firstSlab);
        e.setSecondSlab(secondSlab);
        e.setBonusAmount(firstSlab.multiply(new BigDecimal("0.50"))
            .add(secondSlab.multiply(new BigDecimal("0.75")))
            .setScale(2, RoundingMode.HALF_UP));
        return nonLabourEntryRepository.save(e);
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
}
