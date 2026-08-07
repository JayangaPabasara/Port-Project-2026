package com.targetbonus.controller;

import com.targetbonus.model.Employee;
import com.targetbonus.model.EmployeeCategory;
import com.targetbonus.model.ManpowerEntry;
import com.targetbonus.model.NonLabourEntry;
import com.targetbonus.model.VesselEntry;
import com.targetbonus.payload.response.EmployeeSearchResult;
import com.targetbonus.payload.response.NonLabourEntryResponse;
import com.targetbonus.payload.response.VesselEntryResponse;
import com.targetbonus.repository.EmployeeCategoryRepository;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.ManpowerEntryRepository;
import com.targetbonus.repository.NonLabourEntryRepository;
import com.targetbonus.repository.VesselEntryRepository;
import com.targetbonus.service.NonLabourEntryService;
import com.targetbonus.service.VesselEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Public read-only endpoints for the Data Entry forms' page-load data
 * (dropdowns, live search) — no authentication required, following the
 * same pattern as PublicMasterFilesController.
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/public/data-entry")
public class PublicDataEntryController {

    @Autowired
    private VesselEntryService vesselEntryService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeCategoryRepository employeeCategoryRepository;

    @Autowired
    private ManpowerEntryRepository manpowerEntryRepository;

    @Autowired
    private NonLabourEntryService nonLabourEntryService;

    @Autowired
    private NonLabourEntryRepository nonLabourEntryRepository;

    @Autowired
    private VesselEntryRepository vesselEntryRepository;

    @GetMapping("/vessel-nos-today")
    public ResponseEntity<List<String>> getVesselNosToday() {
        return ResponseEntity.ok(vesselEntryService.getVesselNosForToday());
    }

    @GetMapping("/hatches-today")
    public ResponseEntity<List<String>> getHatchesToday(@RequestParam String vesselNo) {
        return ResponseEntity.ok(vesselEntryService.getHatchesForVesselToday(vesselNo));
    }

    @GetMapping("/shifts-today")
    public ResponseEntity<List<String>> getShiftsToday(@RequestParam String vesselNo, @RequestParam String gangHatchNo) {
        return ResponseEntity.ok(vesselEntryService.getShiftsForVesselHatchToday(vesselNo, gangHatchNo));
    }

    @GetMapping("/employee-search")
    public ResponseEntity<List<EmployeeSearchResult>> searchEmployees(@RequestParam String q) {
        List<Employee> employees = employeeRepository.searchByEmpNoOrName(q);
        List<EmployeeSearchResult> results = employees.stream()
            .map(e -> new EmployeeSearchResult(
                e.getEmpNo(),
                e.getName(),
                e.getEmpCategory(),
                designationFor(e.getEmpCategory()),
                e.getServiceToken()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/vessel-entries-today")
    public ResponseEntity<List<VesselEntryResponse>> getVesselEntriesToday() {
        List<VesselEntryResponse> results = vesselEntryService.getEntriesByDate(LocalDate.now()).stream()
            .map(VesselEntryResponse::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/vessel-entries-month")
    public ResponseEntity<List<VesselEntryResponse>> getVesselEntriesForMonth(
            @RequestParam int month, @RequestParam int year) {
        List<VesselEntryResponse> results = vesselEntryService
            .getEntriesForCreatedMonth(month, year).stream()
            .map(VesselEntryResponse::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    /**
     * GET /api/public/data-entry/vessel-entries-range?from=2025-12-01&to=2025-12-31
     * Same shape as vessel-entries-month, filtered by created_at (entry date)
     * over an explicit date range instead of a calendar month.
     */
    @GetMapping("/vessel-entries-range")
    public ResponseEntity<List<VesselEntryResponse>> getVesselEntriesForRange(
            @RequestParam String from, @RequestParam String to) {
        LocalDateTime fromDt = LocalDate.parse(from).atStartOfDay();
        LocalDateTime toDt = LocalDate.parse(to).atTime(23, 59, 59);
        List<VesselEntryResponse> results = vesselEntryRepository
            .findByCreatedAtBetweenOrderByCreatedAtAsc(fromDt, toDt).stream()
            .map(VesselEntryResponse::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/manpower-entries-month")
    public ResponseEntity<List<Map<String, Object>>> getManpowerForMonth(
            @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(toManpowerRows(manpowerEntryRepository.findByMonthAndYear(month, year)));
    }

    /**
     * GET /api/public/data-entry/manpower-entries-range?from=2025-12-01&to=2025-12-31
     * Same shape as manpower-entries-month, filtered by created_at (entry date)
     * over an explicit date range instead of a calendar month.
     */
    @GetMapping("/manpower-entries-range")
    public ResponseEntity<List<Map<String, Object>>> getManpowerForRange(
            @RequestParam String from, @RequestParam String to) {
        LocalDateTime fromDt = LocalDate.parse(from).atStartOfDay();
        LocalDateTime toDt = LocalDate.parse(to).atTime(23, 59, 59);
        List<ManpowerEntry> entries =
            manpowerEntryRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(fromDt, toDt);
        return ResponseEntity.ok(toManpowerRows(entries));
    }

    private List<Map<String, Object>> toManpowerRows(List<ManpowerEntry> entries) {
        return entries.stream().map(m -> {
            Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("id", m.getId());
            row.put("vesselNo", m.getVesselNo());
            row.put("gangHatchNo", m.getGangHatchNo());
            row.put("dateWorked", m.getDateWorked());
            row.put("shift", m.getShift());
            row.put("shiftLetter", m.getShiftLetter() != null ? m.getShiftLetter() : "A");
            row.put("empNo", m.getEmpNo());
            row.put("computerNo", m.getComputerNo());
            // Prefer token from the manpower entry; fall back to employee.master service token
            if (m.getTokenNo() != null && !m.getTokenNo().isBlank()) {
                row.put("tokenNo", m.getTokenNo());
            } else {
                employeeRepository.findById(m.getEmpNo()).map(Employee::getServiceToken)
                    .ifPresent(t -> row.put("tokenNo", t));
            }

            // Populate employee name and pay office if master file has the record
            employeeRepository.findById(m.getEmpNo()).ifPresent(e -> {
                row.put("employeeName", e.getName());
                row.put("payOffice", e.getPayOffice());
            });
            return row;
        }).collect(Collectors.toList());
    }

    @GetMapping("/non-labour-entries")
    public ResponseEntity<List<NonLabourEntryResponse>> getNonLabourEntries(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            return ResponseEntity.ok(toNonLabourRows(nonLabourEntryService.getByMonthAndYear(month, year)));
        } catch (Exception ex) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * GET /api/public/data-entry/non-labour-entries-range?from=2025-12-01&to=2025-12-31
     * Same shape as non-labour-entries, filtered by created_at (entry date)
     * over an explicit date range instead of a calendar month.
     */
    @GetMapping("/non-labour-entries-range")
    public ResponseEntity<List<NonLabourEntryResponse>> getNonLabourEntriesForRange(
            @RequestParam String from, @RequestParam String to) {
        try {
            LocalDateTime fromDt = LocalDate.parse(from).atStartOfDay();
            LocalDateTime toDt = LocalDate.parse(to).atTime(23, 59, 59);
            List<NonLabourEntry> entries =
                nonLabourEntryRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(fromDt, toDt);
            return ResponseEntity.ok(toNonLabourRows(entries));
        } catch (Exception ex) {
            return ResponseEntity.ok(List.of());
        }
    }

    private List<NonLabourEntryResponse> toNonLabourRows(List<NonLabourEntry> entries) {
        return entries.stream().map(e -> {
            Employee emp = employeeRepository.findById(e.getEmpNo()).orElse(null);
            return NonLabourEntryResponse.fromEntry(e, emp);
        }).collect(Collectors.toList());
    }

    /**
     * GET /api/public/data-entry/vessel-name?vesselNo=25-4419
     * Returns the most recently recorded vessel name for a given
     * vessel number so the Vessel Information form can auto-fill it.
     * Returns {"vesselName": "MV OCEAN STAR"} or {"vesselName": null}
     */
    @GetMapping("/vessel-name")
    public ResponseEntity<java.util.Map<String, String>> getVesselName(
            @RequestParam String vesselNo) {
        String name = vesselEntryRepository
            .findTopByVesselNoAndVesselNameIsNotNullOrderByDateWorkedDesc(
                vesselNo.trim())
            .map(VesselEntry::getVesselName)
            .orElse(null);
        return ResponseEntity.ok(java.util.Map.of(
            "vesselName", name != null ? name : ""
        ));
    }

    private String designationFor(Integer empCategory) {
        if (empCategory == null) {
            return null;
        }
        return employeeCategoryRepository.findById(empCategory)
            .map(EmployeeCategory::getDesignation)
            .orElse(null);
    }
}
