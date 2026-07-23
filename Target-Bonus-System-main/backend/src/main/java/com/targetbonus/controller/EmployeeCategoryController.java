package com.targetbonus.controller;

import com.targetbonus.model.EmployeeCategory;
import com.targetbonus.payload.request.EmployeeCategoryRequest;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.service.EmployeeCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/employee-categories")
@PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
public class EmployeeCategoryController {

    @Autowired
    private EmployeeCategoryService employeeCategoryService;

    @GetMapping
    public List<EmployeeCategory> getAllCategories() {
        return employeeCategoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeCategory> getCategoryById(@PathVariable Integer id) {
        return employeeCategoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createCategory(@RequestBody EmployeeCategoryRequest request) {
        try {
            EmployeeCategory category = employeeCategoryService.createCategory(request.getEmpCat(), request.getDesignation());
            return ResponseEntity.status(HttpStatus.CREATED).body(category);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Integer id, @RequestBody EmployeeCategoryRequest request) {
        try {
            EmployeeCategory category = employeeCategoryService.updateCategory(id, request.getDesignation());
            return ResponseEntity.ok(category);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Integer id) {
        try {
            employeeCategoryService.deleteCategory(id);
            return ResponseEntity.ok(new MessageResponse("Employee category deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
