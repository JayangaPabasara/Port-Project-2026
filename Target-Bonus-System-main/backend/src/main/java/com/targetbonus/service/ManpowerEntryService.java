package com.targetbonus.service;

import com.targetbonus.model.ManpowerEntry;
import com.targetbonus.model.NonLabourEntry;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.ManpowerEntryRepository;
import com.targetbonus.repository.NonLabourEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ManpowerEntryService {

    @Autowired
    private ManpowerEntryRepository manpowerEntryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private NonLabourEntryRepository nonLabourEntryRepository;

    public ManpowerEntry createEntry(ManpowerEntry entry) {
        if (!employeeRepository.existsById(entry.getEmpNo())) {
            throw new IllegalArgumentException("Employee not found: " + entry.getEmpNo());
        }

        if (entry.getShiftLetter() == null || entry.getShiftLetter().isBlank()) {
            entry.setShiftLetter("A"); // default gang letter
        }

        if (manpowerEntryRepository.existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetterAndEmpNo(
                entry.getVesselNo(), entry.getGangHatchNo(),
                entry.getDateWorked(), entry.getShift(), entry.getShiftLetter(), entry.getEmpNo())) {
            throw new IllegalArgumentException("Employee " + entry.getEmpNo() +
                " is already registered for this shift.");
        }

        validateNotAlreadyNonLabour(entry);

        return manpowerEntryRepository.save(entry);
    }

    /**
     * Cross-type check: an employee cannot be recorded as NON-LABOUR
     * (non_labour_entries) and LABOUR for the same empNo + work date with an
     * overlapping shift. 'DN' overlaps with everything since it covers both
     * Day and Night.
     */
    private void validateNotAlreadyNonLabour(ManpowerEntry entry) {
        List<NonLabourEntry> nlRows = nonLabourEntryRepository
            .findByEmpNoAndWorkDate(entry.getEmpNo(), entry.getDateWorked());
        boolean clash = nlRows.stream()
            .anyMatch(n -> shiftsOverlap(n.getShift(), entry.getShift()));
        if (clash) {
            throw new IllegalArgumentException("Employee " + entry.getEmpNo() +
                " is already recorded as NON-LABOUR on " + entry.getDateWorked() +
                " for this shift; the same person cannot also be labour on the same " +
                "date and shift.");
        }
    }

    private boolean shiftsOverlap(String a, String b) {
        if (a == null || b == null) return false;
        return a.equals(b) || "DN".equals(a) || "DN".equals(b);
    }

    public List<ManpowerEntry> getEntriesForShift(String vesselNo, String hatch,
                                                   LocalDate date, String shift, String shiftLetter) {
        String letter = (shiftLetter == null || shiftLetter.isBlank()) ? "A" : shiftLetter;
        return manpowerEntryRepository
            .findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(vesselNo, hatch, date, shift, letter);
    }

    public List<ManpowerEntry> getAllEntries() {
        return manpowerEntryRepository.findAll();
    }

    public Optional<ManpowerEntry> getEntryById(Long id) {
        return manpowerEntryRepository.findById(id);
    }

    public ManpowerEntry updateEntry(ManpowerEntry entry) {
        return manpowerEntryRepository.save(entry);
    }

    public void deleteEntry(Long id) {
        if (!manpowerEntryRepository.existsById(id)) {
            throw new IllegalArgumentException("Manpower entry not found: " + id);
        }
        manpowerEntryRepository.deleteById(id);
    }
}
