package com.targetbonus.controller;

import com.targetbonus.model.Employee;
import com.targetbonus.payload.request.EmployeeRequest;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/{empNo}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<Employee> getEmployeeByEmpNo(@PathVariable Integer empNo) {
        return employeeService.getEmployeeByEmpNo(empNo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> createEmployee(@RequestBody EmployeeRequest request) {
        try {
            Employee employee = new Employee(request.getEmpNo(), request.getName(), request.getEmpCategory(),
                    request.getServiceToken(), request.getPayOffice());
            Employee saved = employeeService.createEmployee(employee);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{empNo}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> updateEmployee(@PathVariable Integer empNo, @RequestBody EmployeeRequest request) {
        try {
            Employee employee = new Employee(empNo, request.getName(), request.getEmpCategory(),
                    request.getServiceToken(), request.getPayOffice());
            Employee updated = employeeService.updateEmployee(empNo, employee);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{empNo}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> deleteEmployee(@PathVariable Integer empNo) {
        try {
            employeeService.deleteEmployee(empNo);
            return ResponseEntity.ok(new MessageResponse("Employee deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
