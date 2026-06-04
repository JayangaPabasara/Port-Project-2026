package com.targetbonus.controller;

import com.targetbonus.payload.request.BonusRequestDTO;
import com.targetbonus.payload.response.BonusResponseDTO;
import com.targetbonus.service.BonusCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/bonus")
public class BonusController {

    @Autowired
    private BonusCalculationService bonusService;

    @PostMapping("/calculate")
    public ResponseEntity<BonusResponseDTO> calculateBonus(
            @RequestBody BonusRequestDTO request) {
        return ResponseEntity.ok(bonusService.calculateBonus(request));
    }
}