package com.targetbonus.service;

import com.targetbonus.model.Employee;
import com.targetbonus.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /**
     * empNo is the table's primary key (there is no separate surrogate id), so
     * renaming it can't be done by mutating a managed entity's @Id in place —
     * Hibernate rejects that on flush. Instead this looks the record up by its
     * CURRENT key (currentEmpNo, the id the record was opened with) and, if the
     * request carries a different empNo, atomically deletes the old row and
     * inserts a fresh one under the new key within a single transaction so no
     * duplicate or orphaned row is ever visible.
     */
    @Transactional
    public Employee updateEmployee(Integer currentEmpNo, Employee updated) {
        Employee employee = employeeRepository.findById(currentEmpNo)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + currentEmpNo));

        Integer newEmpNo = updated.getEmpNo();
        if (newEmpNo == null) {
            throw new IllegalArgumentException("Emp. No is required.");
        }

        if (!newEmpNo.equals(currentEmpNo)) {
            if (employeeRepository.existsById(newEmpNo)) {
                throw new IllegalArgumentException("Employee number already exists: " + newEmpNo);
            }
            employeeRepository.delete(employee);
            employeeRepository.flush();
            Employee renamed = new Employee(newEmpNo, updated.getName(), updated.getEmpCategory(),
                    updated.getServiceToken(), updated.getPayOffice());
            return employeeRepository.save(renamed);
        }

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
