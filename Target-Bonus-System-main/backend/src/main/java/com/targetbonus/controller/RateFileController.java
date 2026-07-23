package com.targetbonus.controller;

import com.targetbonus.model.RateFile;
import com.targetbonus.payload.request.RateFileRequest;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.service.RateFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/rate-files")
@PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
public class RateFileController {

    @Autowired
    private RateFileService rateFileService;

    @GetMapping
    public List<RateFile> getAllRates() {
        return rateFileService.getAllRates();
    }

    @GetMapping("/{cargoCode}")
    public ResponseEntity<RateFile> getRateByCargoCode(@PathVariable Integer cargoCode) {
        return rateFileService.getRateByCargoCode(cargoCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRate(@RequestBody RateFileRequest request) {
        try {
            RateFile rate = new RateFile(request.getCargoCode(), request.getCargoDetails(), request.getTarget1(), request.getTarget2());
            RateFile saved = rateFileService.createRate(rate);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{cargoCode}")
    public ResponseEntity<?> updateRate(@PathVariable Integer cargoCode, @RequestBody RateFileRequest request) {
        try {
            RateFile rate = new RateFile(cargoCode, request.getCargoDetails(), request.getTarget1(), request.getTarget2());
            RateFile updated = rateFileService.updateRate(cargoCode, rate);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{cargoCode}")
    public ResponseEntity<?> deleteRate(@PathVariable Integer cargoCode) {
        try {
            rateFileService.deleteRate(cargoCode);
            return ResponseEntity.ok(new MessageResponse("Rate file deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
