package com.targetbonus.service;

import com.targetbonus.model.EmployeeCategory;
import com.targetbonus.repository.EmployeeCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeCategoryService {

    @Autowired
    private EmployeeCategoryRepository employeeCategoryRepository;

    public List<EmployeeCategory> getAllCategories() {
        return employeeCategoryRepository.findAll();
    }

    public Optional<EmployeeCategory> getCategoryById(Integer empCat) {
        return employeeCategoryRepository.findById(empCat);
    }

    public EmployeeCategory createCategory(Integer empCat, String designation) {
        if (employeeCategoryRepository.existsById(empCat)) {
            throw new IllegalArgumentException("Employee category already exists: " + empCat);
        }
        EmployeeCategory category = new EmployeeCategory(empCat, designation);
        return employeeCategoryRepository.save(category);
    }

    public EmployeeCategory updateCategory(Integer empCat, String designation) {
        EmployeeCategory category = employeeCategoryRepository.findById(empCat)
                .orElseThrow(() -> new IllegalArgumentException("Employee category not found: " + empCat));
        category.setDesignation(designation);
        return employeeCategoryRepository.save(category);
    }

    public void deleteCategory(Integer empCat) {
        if (!employeeCategoryRepository.existsById(empCat)) {
            throw new IllegalArgumentException("Employee category not found: " + empCat);
        }
        employeeCategoryRepository.deleteById(empCat);
    }
}
