package com.targetbonus.controller;

import com.targetbonus.model.Employee;
import com.targetbonus.model.ManpowerEntry;
import com.targetbonus.model.NonLabourEntry;
import com.targetbonus.model.VesselEntry;
import com.targetbonus.payload.response.export.EmployeeExportRow;
import com.targetbonus.payload.response.export.ManpowerExportRow;
import com.targetbonus.payload.response.export.NonLabourExportRow;
import com.targetbonus.payload.response.export.VesselEntryExportRow;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.repository.ManpowerEntryRepository;
import com.targetbonus.repository.NonLabourEntryRepository;
import com.targetbonus.repository.VesselEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Public read-only export endpoints for the PDF/Excel export buttons.
 * Filtered by created_at (entry date), not work_date — consistent with
 * the rest of the Data Entry filtering pattern.
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/public/export")
public class PublicExportController {

    @Autowired
    private VesselEntryRepository vesselEntryRepository;
    @Autowired
    private ManpowerEntryRepository manpowerEntryRepository;
    @Autowired
    private NonLabourEntryRepository nonLabourEntryRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * GET /api/public/export/employees?from=2025-12-01&to=2025-12-31
     * The employees table has no created_at filtering history yet,
     * so this always returns all employees.
     */
    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeExportRow>> exportEmployees(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        List<Employee> employees = employeeRepository.findAllByOrderByEmpNoAsc();
        List<EmployeeExportRow> result = employees.stream()
            .map(e -> new EmployeeExportRow(
                e.getEmpNo(), e.getName(),
                e.getEmpCategory() != null ? e.getEmpCategory() : 0,
                e.getServiceToken(), e.getPayOffice()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/public/export/vessel-entries?from=2025-12-01&to=2025-12-31
     */
    @GetMapping("/vessel-entries")
    public ResponseEntity<List<VesselEntryExportRow>> exportVesselEntries(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        List<VesselEntry> entries = resolveRange(from, to)
            .map(r -> vesselEntryRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(r[0], r[1]))
            .orElseGet(vesselEntryRepository::findAllByOrderByCreatedAtAsc);

        List<VesselEntryExportRow> result = entries.stream()
            .map(e -> new VesselEntryExportRow(
                e.getVesselNo(), e.getGangHatchNo(),
                e.getDateWorked() != null ? e.getDateWorked().toString() : "",
                (e.getShiftLetter() != null ? e.getShiftLetter() : "A") + "-"
                    + ("D".equals(e.getShift()) ? "Day" : "Night"),
                e.getVesselName(), e.getWorkPoint(),
                e.getActualStartTime() != null ? e.getActualStartTime().toString().substring(0, 5) : "",
                e.getActualStopTime() != null ? e.getActualStopTime().toString().substring(0, 5) : "",
                e.getDetention() != null ? e.getDetention().toString() : "0",
                e.getCargoCode() != null ? e.getCargoCode().toString() : "",
                e.getCargoDetails(), e.getTonnage() != null ? e.getTonnage().toString() : "",
                e.getCreatedAt() != null ? e.getCreatedAt().toLocalDate().toString() : ""))
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/public/export/manpower-entries?from=...&to=...
     */
    @GetMapping("/manpower-entries")
    public ResponseEntity<List<ManpowerExportRow>> exportManpowerEntries(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        List<ManpowerEntry> entries = resolveRange(from, to)
            .map(r -> manpowerEntryRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(r[0], r[1]))
            .orElseGet(manpowerEntryRepository::findAllByOrderByCreatedAtAsc);

        List<ManpowerExportRow> result = entries.stream()
            .map(e -> {
                String empName = employeeRepository.findById(e.getEmpNo())
                    .map(Employee::getName).orElse("");
                return new ManpowerExportRow(
                    e.getVesselNo(), e.getGangHatchNo(),
                    e.getDateWorked() != null ? e.getDateWorked().toString() : "",
                    (e.getShiftLetter() != null ? e.getShiftLetter() : "A") + "-"
                        + ("D".equals(e.getShift()) ? "Day" : "Night"),
                    e.getEmpNo(), empName, e.getTokenNo(),
                    e.getProcessedFlag() != null ? e.getProcessedFlag() : "—",
                    e.getCreatedAt() != null ? e.getCreatedAt().toLocalDate().toString() : "");
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/public/export/non-labour-entries?from=...&to=...
     */
    @GetMapping("/non-labour-entries")
    public ResponseEntity<List<NonLabourExportRow>> exportNonLabourEntries(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        List<NonLabourEntry> entries = resolveRange(from, to)
            .map(r -> nonLabourEntryRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(r[0], r[1]))
            .orElseGet(nonLabourEntryRepository::findAllByOrderByCreatedAtAsc);

        List<NonLabourExportRow> result = entries.stream()
            .map(e -> {
                String empName = employeeRepository.findById(e.getEmpNo())
                    .map(Employee::getName).orElse("");
                return new NonLabourExportRow(
                    e.getEmpNo(), empName,
                    e.getVesselNo() != null ? e.getVesselNo() : "",
                    e.getWorkDate() != null ? e.getWorkDate().toString() : "",
                    e.getShift() != null ? e.getShift() : "",
                    e.getFirstSlab() != null ? e.getFirstSlab().toString() : "0",
                    e.getSecondSlab() != null ? e.getSecondSlab().toString() : "0",
                    e.getBonusAmount() != null ? e.getBonusAmount().toString() : "0",
                    e.getProcessedFlag() != null ? e.getProcessedFlag() : "—",
                    e.getCreatedAt() != null ? e.getCreatedAt().toLocalDate().toString() : "");
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private java.util.Optional<LocalDateTime[]> resolveRange(String from, String to) {
        if (from == null || to == null) {
            return java.util.Optional.empty();
        }
        LocalDateTime fromDt = LocalDate.parse(from).atStartOfDay();
        LocalDateTime toDt = LocalDate.parse(to).atTime(23, 59, 59);
        return java.util.Optional.of(new LocalDateTime[] { fromDt, toDt });
    }
}
