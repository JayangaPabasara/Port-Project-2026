package com.targetbonus.controller;

import com.targetbonus.service.BonusRateSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Exposes the two editable bonus multipliers for the Rate File page.
 *
 *  GET  /api/public/bonus-rates      → read (public, so live previews & the
 *                                       Rate File page can display current values
 *                                       without auth, matching /api/public/rate-files)
 *  PUT  /api/bonus-rates             → update (ADMIN only)
 */
@RestController
public class BonusRateController {

    @Autowired
    private BonusRateSettingsService rateService;

    @GetMapping("/api/public/bonus-rates")
    public ResponseEntity<?> getRates() {
        return ResponseEntity.ok(Map.of(
            "slab1Rate", rateService.getSlab1Rate().toPlainString(),
            "slab2Rate", rateService.getSlab2Rate().toPlainString()
        ));
    }

    @PutMapping("/api/bonus-rates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRates(@RequestBody Map<String, String> body) {
        try {
            BigDecimal slab1 = new BigDecimal(body.get("slab1Rate").trim());
            BigDecimal slab2 = new BigDecimal(body.get("slab2Rate").trim());
            String user = SecurityContextHolder.getContext().getAuthentication().getName();
            rateService.updateRates(slab1, slab2, user);
            return ResponseEntity.ok(Map.of(
                "slab1Rate", slab1.toPlainString(),
                "slab2Rate", slab2.toPlainString()
            ));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Invalid slab rates. Provide numeric, non-negative values."));
        }
    }
}
