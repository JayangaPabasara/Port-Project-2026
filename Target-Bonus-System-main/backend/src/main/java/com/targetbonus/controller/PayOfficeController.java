package com.targetbonus.controller;

import com.targetbonus.model.PayOffice;
import com.targetbonus.payload.request.PayOfficeRequest;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.service.PayOfficeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/pay-offices")
@PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
public class PayOfficeController {

    @Autowired
    private PayOfficeService payOfficeService;

    @GetMapping
    public List<PayOffice> getAllPayOffices() {
        return payOfficeService.getAllPayOffices();
    }

    @PostMapping
    public ResponseEntity<?> addPayOffice(@RequestBody PayOfficeRequest request) {
        try {
            PayOffice payOffice = payOfficeService.addPayOffice(request.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(payOffice);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayOffice(@PathVariable Long id) {
        try {
            payOfficeService.deletePayOffice(id);
            return ResponseEntity.ok(new MessageResponse("Pay office deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
