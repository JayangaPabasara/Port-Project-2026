package com.targetbonus.controller;

import com.targetbonus.model.Employee;
import com.targetbonus.model.ManpowerEntry;
import com.targetbonus.payload.request.ManpowerEntryRequest;
import com.targetbonus.payload.response.ManpowerEntryResponse;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.service.ManpowerEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/manpower-entries")
public class ManpowerEntryController {

    @Autowired
    private ManpowerEntryService manpowerEntryService;

    @Autowired
    private EmployeeRepository employeeRepository;

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.getName() != null) ? auth.getName() : "system";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> createEntry(@RequestBody ManpowerEntryRequest request) {
        try {
            // Validate employee exists before creating an entry
            if (!employeeRepository.existsById(request.getEmpNo())) {
                throw new IllegalArgumentException("Employee not found: " + request.getEmpNo());
            }
            ManpowerEntry entry = new ManpowerEntry();
            entry.setVesselNo(request.getVesselNo());
            entry.setGangHatchNo(request.getGangHatchNo());
            entry.setDateWorked(request.getDateWorked());
            entry.setShift(request.getShift());
            entry.setShiftLetter(request.getShiftLetter() != null ? request.getShiftLetter() : "A");
            entry.setEmpNo(request.getEmpNo());
            entry.setComputerNo(request.getComputerNo());
            entry.setCreatedBy(currentUsername());
            // If token not provided, prefer the employee's service token from master file
            if (request.getTokenNo() != null && !request.getTokenNo().isBlank()) {
                entry.setTokenNo(request.getTokenNo());
            } else {
                employeeRepository.findById(request.getEmpNo())
                    .map(e -> e.getServiceToken())
                    .ifPresent(entry::setTokenNo);
            }

            ManpowerEntry saved = manpowerEntryService.createEntry(entry);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public List<ManpowerEntryResponse> getAllEntries() {
        return manpowerEntryService.getAllEntries().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @GetMapping("/by-shift")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public List<ManpowerEntryResponse> getEntriesForShift(
            @RequestParam String vesselNo,
            @RequestParam String gangHatchNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateWorked,
            @RequestParam String shift,
            @RequestParam(required = false) String shiftLetter) {
        return manpowerEntryService.getEntriesForShift(vesselNo, gangHatchNo, dateWorked, shift, shiftLetter).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> updateEntry(@PathVariable Long id, @RequestBody ManpowerEntryRequest request) {
        try {
            ManpowerEntry entry = manpowerEntryService.getEntryById(id)
                .orElseThrow(() -> new IllegalArgumentException("Manpower entry not found: " + id));

            if (!employeeRepository.existsById(request.getEmpNo())) {
                throw new IllegalArgumentException("Employee not found: " + request.getEmpNo());
            }

            // createdBy is intentionally left untouched here — it reflects
            // the original enterer and must not be overwritten on update.
            entry.setEmpNo(request.getEmpNo());
            entry.setComputerNo(request.getComputerNo());
            entry.setTokenNo(request.getTokenNo());
            ManpowerEntry saved = manpowerEntryService.updateEntry(entry);
            return ResponseEntity.ok(toResponse(saved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> deleteEntry(@PathVariable Long id) {
        try {
            manpowerEntryService.deleteEntry(id);
            return ResponseEntity.ok(new MessageResponse("Manpower entry deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    private ManpowerEntryResponse toResponse(ManpowerEntry entry) {
        String employeeName = employeeRepository.findById(entry.getEmpNo())
            .map(Employee::getName)
            .orElse(null);
        return ManpowerEntryResponse.fromEntity(entry, employeeName);
    }
}
