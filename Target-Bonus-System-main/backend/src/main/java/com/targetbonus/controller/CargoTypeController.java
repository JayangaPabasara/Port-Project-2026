package com.targetbonus.controller;

import com.targetbonus.model.CargoType;
import com.targetbonus.payload.request.CargoTypeRequest;
import com.targetbonus.payload.response.CargoTypeResponse;
import com.targetbonus.service.CargoTypeService;
import com.targetbonus.util.UserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/cargo-types")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class CargoTypeController {

    @Autowired
    private CargoTypeService cargoTypeService;

    @GetMapping
    public ResponseEntity<List<CargoTypeResponse>> getAllCargoTypes() {
        List<CargoType> cargoTypes = cargoTypeService.getAllCargoTypes();
        List<CargoTypeResponse> responses = cargoTypes.stream()
                .map(CargoTypeResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/active")
    public ResponseEntity<List<CargoTypeResponse>> getActiveCargoTypes() {
        List<CargoType> cargoTypes = cargoTypeService.getActiveCargoTypes();
        List<CargoTypeResponse> responses = cargoTypes.stream()
                .map(CargoTypeResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CargoTypeResponse> getCargoTypeById(@PathVariable Long id) {
        return cargoTypeService.getCargoTypeById(id)
                .map(cargoType -> ResponseEntity.ok(new CargoTypeResponse(cargoType)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createCargoType(@Valid @RequestBody CargoTypeRequest request) {
        try {
            String username = UserUtil.getCurrentUsername();
            CargoType cargoType = cargoTypeService.createCargoType(request, username);
            return ResponseEntity.status(HttpStatus.CREATED).body(new CargoTypeResponse(cargoType));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCargoType(@PathVariable Long id, @Valid @RequestBody CargoTypeRequest request) {
        try {
            CargoType cargoType = cargoTypeService.updateCargoType(id, request);
            return ResponseEntity.ok(new CargoTypeResponse(cargoType));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCargoType(@PathVariable Long id) {
        try {
            cargoTypeService.deleteCargoType(id);
            return ResponseEntity.ok(new com.targetbonus.payload.response.MessageResponse("Cargo type deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<CargoTypeResponse> toggleActiveStatus(@PathVariable Long id) {
        try {
            CargoType cargoType = cargoTypeService.toggleActiveStatus(id);
            return ResponseEntity.ok(new CargoTypeResponse(cargoType));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

