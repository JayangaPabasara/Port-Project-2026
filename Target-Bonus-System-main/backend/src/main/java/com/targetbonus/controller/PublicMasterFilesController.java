package com.targetbonus.controller;

import com.targetbonus.model.Employee;
import com.targetbonus.model.EmployeeCategory;
import com.targetbonus.model.PayOffice;
import com.targetbonus.model.RateFile;
import com.targetbonus.service.EmployeeCategoryService;
import com.targetbonus.service.EmployeeService;
import com.targetbonus.service.PayOfficeService;
import com.targetbonus.service.RateFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public read-only endpoints for master file reference data.
 * No authentication required — these are used for page load data
 * (dropdowns, tables) on pages that are already protected by
 * the frontend ProtectedRoute component.
 *
 * Pattern: same as PublicCargoTypeController which serves
 * /api/public/cargo-types/active for the TestLabourPayment dropdown.
 *
 * Place this file at:
 * backend/src/main/java/com/targetbonus/controller/PublicMasterFilesController.java
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/public")
public class PublicMasterFilesController {

    @Autowired
    private EmployeeCategoryService employeeCategoryService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private RateFileService rateFileService;

    @Autowired
    private PayOfficeService payOfficeService;

    /**
     * GET /api/public/employee-categories
     * Returns all employee categories for the Emp. Category dropdown
     * in the Employee Master File form.
     */
    @GetMapping("/employee-categories")
    public ResponseEntity<List<EmployeeCategory>> getAllCategories() {
        return ResponseEntity.ok(employeeCategoryService.getAllCategories());
    }

    /**
     * GET /api/public/employees
     * Returns all employees for the Employee table on the Employee page.
     */
    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    /**
     * GET /api/public/rate-files
     * Returns all rate file records for the Rate File table.
     */
    @GetMapping("/rate-files")
    public ResponseEntity<List<RateFile>> getAllRates() {
        return ResponseEntity.ok(rateFileService.getAllRates());
    }

    /**
     * GET /api/public/pay-offices
     * Returns all pay offices for the Pay Office dropdown
     * in the Employee Master File form.
     */
    @GetMapping("/pay-offices")
    public ResponseEntity<List<PayOffice>> getAllPayOffices() {
        return ResponseEntity.ok(payOfficeService.getAllPayOffices());
    }
}