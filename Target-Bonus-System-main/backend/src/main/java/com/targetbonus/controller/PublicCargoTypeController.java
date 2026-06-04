package com.targetbonus.controller;

import com.targetbonus.model.CargoType;
import com.targetbonus.payload.response.CargoTypeResponse;
import com.targetbonus.service.CargoTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/public/cargo-types")
public class PublicCargoTypeController {

    @Autowired
    private CargoTypeService cargoTypeService;

    @GetMapping("/active")
    public ResponseEntity<List<CargoTypeResponse>> getActiveCargoTypes() {
        List<CargoType> cargoTypes = cargoTypeService.getActiveCargoTypes();
        List<CargoTypeResponse> responses = cargoTypes.stream()
                .map(CargoTypeResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}

