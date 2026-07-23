package com.targetbonus.service;

import com.targetbonus.model.Employee;
import com.targetbonus.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeByEmpNo(Integer empNo) {
        return employeeRepository.findById(empNo);
    }

    public Employee createEmployee(Employee employee) {
        if (employeeRepository.existsById(employee.getEmpNo())) {
            throw new IllegalArgumentException("Employee number already exists: " + employee.getEmpNo());
        }
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Integer empNo, Employee updated) {
        Employee employee = employeeRepository.findById(empNo)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + empNo));
        employee.setName(updated.getName());
        employee.setEmpCategory(updated.getEmpCategory());
        employee.setServiceToken(updated.getServiceToken());
        employee.setPayOffice(updated.getPayOffice());
        return employeeRepository.save(employee);
    }

    public void deleteEmployee(Integer empNo) {
        if (!employeeRepository.existsById(empNo)) {
            throw new IllegalArgumentException("Employee not found: " + empNo);
        }
        employeeRepository.deleteById(empNo);
    }
}
