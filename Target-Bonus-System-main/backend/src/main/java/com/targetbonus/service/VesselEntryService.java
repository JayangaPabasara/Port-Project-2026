package com.targetbonus.service;

import com.targetbonus.model.VesselEntry;
import com.targetbonus.repository.RateFileRepository;
import com.targetbonus.repository.VesselEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class VesselEntryService {

    @Autowired
    private VesselEntryRepository vesselEntryRepository;

    @Autowired
    private RateFileRepository rateFileRepository;

    public VesselEntry createEntry(VesselEntry entry) {
        if (entry.getShiftLetter() == null || entry.getShiftLetter().isBlank()) {
            entry.setShiftLetter("A"); // default gang letter
        }
        if (vesselEntryRepository.existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
                entry.getVesselNo(), entry.getGangHatchNo(),
                entry.getDateWorked(), entry.getShift(), entry.getShiftLetter())) {
            throw new IllegalArgumentException(
                "A record for Vessel " + entry.getVesselNo() +
                " Hatch " + entry.getGangHatchNo() +
                " on " + entry.getDateWorked() +
                " Shift " + entry.getShiftLetter() + "-" + entry.getShift() + " already exists.");
        }
        if (entry.getCargoCode() != null && (entry.getCargoDetails() == null || entry.getCargoDetails().isBlank())) {
            rateFileRepository.findById(entry.getCargoCode()).ifPresent(rf -> entry.setCargoDetails(rf.getCargoDetails()));
        }
        return vesselEntryRepository.save(entry);
    }

    public List<VesselEntry> getAllEntries() {
        return vesselEntryRepository.findAll();
    }

    public List<VesselEntry> getEntriesByDate(LocalDate date) {
        return vesselEntryRepository.findByDateWorked(date);
    }

    public List<String> getVesselNosForToday() {
        return vesselEntryRepository.findDistinctVesselNosByDate(LocalDate.now());
    }

    public List<String> getHatchesForVesselToday(String vesselNo) {
        return vesselEntryRepository.findHatchesByVesselAndDate(vesselNo, LocalDate.now());
    }

    public List<String> getShiftsForVesselHatchToday(String vesselNo, String hatch) {
        return vesselEntryRepository.findShiftsByVesselHatchDate(vesselNo, hatch, LocalDate.now());
    }

    public List<VesselEntry> getEntriesForDateRange(LocalDate start, LocalDate end) {
        return vesselEntryRepository.findByDateWorkedBetweenOrderByDateWorkedAsc(start, end);
    }

    public List<VesselEntry> getEntriesForCreatedMonth(int month, int year) {
        return vesselEntryRepository.findByCreatedMonthAndYear(month, year);
    }

    public Optional<VesselEntry> getEntryById(Long id) {
        return vesselEntryRepository.findById(id);
    }

    public VesselEntry updateEntry(VesselEntry entry) {
        if (entry.getShiftLetter() == null || entry.getShiftLetter().isBlank()) {
            entry.setShiftLetter("A"); // default gang letter
        }
        if (vesselEntryRepository.existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetterAndIdNot(
                entry.getVesselNo(), entry.getGangHatchNo(),
                entry.getDateWorked(), entry.getShift(), entry.getShiftLetter(), entry.getId())) {
            throw new IllegalArgumentException(
                "A record for Vessel " + entry.getVesselNo() +
                " Hatch " + entry.getGangHatchNo() +
                " on " + entry.getDateWorked() +
                " Shift " + entry.getShiftLetter() + "-" + entry.getShift() + " already exists.");
        }
        if (entry.getCargoCode() != null && (entry.getCargoDetails() == null || entry.getCargoDetails().isBlank())) {
            rateFileRepository.findById(entry.getCargoCode()).ifPresent(rf -> entry.setCargoDetails(rf.getCargoDetails()));
        }
        return vesselEntryRepository.save(entry);
    }

    public void deleteEntry(Long id) {
        if (!vesselEntryRepository.existsById(id)) {
            throw new IllegalArgumentException("Vessel entry not found: " + id);
        }
        vesselEntryRepository.deleteById(id);
    }
}
