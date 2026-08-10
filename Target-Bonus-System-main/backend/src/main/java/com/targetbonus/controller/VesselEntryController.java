package com.targetbonus.controller;

import com.targetbonus.model.VesselEntry;
import com.targetbonus.payload.request.VesselEntryRequest;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.payload.response.VesselEntryResponse;
import com.targetbonus.service.VesselEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/vessel-entries")
public class VesselEntryController {

    @Autowired
    private VesselEntryService vesselEntryService;

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.getName() != null) ? auth.getName() : "system";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> createEntry(@Valid @RequestBody VesselEntryRequest request) {
        try {
            VesselEntry entry = new VesselEntry();
            entry.setVesselNo(request.getVesselNo());
            entry.setGangHatchNo(request.getGangHatchNo());
            entry.setDateWorked(request.getDateWorked());
            entry.setShift(request.getShift());
            entry.setShiftLetter(request.getShiftLetter() != null ? request.getShiftLetter() : "A");
            entry.setVesselName(request.getVesselName());
            entry.setWorkPoint(request.getWorkPoint());
            entry.setActualStartTime(parseTime(request.getActualStartTime()));
            entry.setActualStopTime(parseTime(request.getActualStopTime()));
            entry.setDetention(request.getDetention());
            entry.setCargoCode(request.getCargoCode());
            entry.setCargoDetails(request.getCargoDetails());
            entry.setTonnage(request.getTonnage());
            entry.setCreatedBy(currentUsername());

            VesselEntry saved = vesselEntryService.createEntry(entry);
            return ResponseEntity.status(HttpStatus.CREATED).body(VesselEntryResponse.fromEntity(saved));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid time format, expected HH:mm"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public List<VesselEntryResponse> getAllEntries() {
        return vesselEntryService.getAllEntries().stream()
            .map(VesselEntryResponse::fromEntity)
            .collect(Collectors.toList());
    }

    @GetMapping("/by-date")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public List<VesselEntryResponse> getEntriesByDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return vesselEntryService.getEntriesByDate(date).stream()
            .map(VesselEntryResponse::fromEntity)
            .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> updateEntry(@PathVariable Long id, @Valid @RequestBody VesselEntryRequest request) {
        try {
            VesselEntry entry = vesselEntryService.getEntryById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vessel entry not found: " + id));

            // createdBy is intentionally left untouched here — it reflects
            // the original enterer and must not be overwritten on update.

            // vesselNo/gangHatchNo/dateWorked/shift feed the record's composite
            // business key, but the update below always targets the row by its
            // primary key `id`, so changing them here renames the key in place
            // instead of creating a duplicate row.
            entry.setVesselNo(request.getVesselNo());
            entry.setGangHatchNo(request.getGangHatchNo());
            entry.setDateWorked(request.getDateWorked());
            entry.setShift(request.getShift());
            entry.setShiftLetter(request.getShiftLetter() != null ? request.getShiftLetter() : "A");
            entry.setVesselName(request.getVesselName());
            entry.setWorkPoint(request.getWorkPoint());
            entry.setActualStartTime(parseTime(request.getActualStartTime()));
            entry.setActualStopTime(parseTime(request.getActualStopTime()));
            entry.setDetention(request.getDetention());
            entry.setCargoCode(request.getCargoCode());
            entry.setCargoDetails(request.getCargoDetails());
            entry.setTonnage(request.getTonnage());

            VesselEntry saved = vesselEntryService.updateEntry(entry);
            return ResponseEntity.ok(VesselEntryResponse.fromEntity(saved));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid time format, expected HH:mm"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> deleteEntry(@PathVariable Long id) {
        try {
            vesselEntryService.deleteEntry(id);
            return ResponseEntity.ok(new MessageResponse("Vessel entry deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    private LocalTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalTime.parse(value);
    }
}
