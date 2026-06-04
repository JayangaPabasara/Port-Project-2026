package com.targetbonus.controller;

import com.targetbonus.model.Special;
import com.targetbonus.service.SpecialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/specials")
public class SpecialController {

    @Autowired
    private SpecialService specialService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<Special> getAllSpecials() {
        return specialService.getAllSpecials();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Special> getSpecialById(@PathVariable Long id) {
        return specialService.getSpecialById(id)
                .map(special -> ResponseEntity.ok().body(special))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Special createSpecial(@Valid @RequestBody Special special) {
        return specialService.createSpecial(special);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Special> updateSpecial(@PathVariable Long id, @Valid @RequestBody Special specialDetails) {
        try {
            Special updatedSpecial = specialService.updateSpecial(id, specialDetails);
            return ResponseEntity.ok(updatedSpecial);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteSpecial(@PathVariable Long id) {
        try {
            specialService.deleteSpecial(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

