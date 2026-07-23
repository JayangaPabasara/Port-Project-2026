package com.targetbonus.service;

import com.targetbonus.model.PayOffice;
import com.targetbonus.repository.PayOfficeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PayOfficeService {

    @Autowired
    private PayOfficeRepository payOfficeRepository;

    public List<PayOffice> getAllPayOffices() {
        return payOfficeRepository.findAll();
    }

    public PayOffice addPayOffice(String name) {
        if (payOfficeRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Office already exists: " + name);
        }
        return payOfficeRepository.save(new PayOffice(name));
    }

    public void deletePayOffice(Long id) {
        if (!payOfficeRepository.existsById(id)) {
            throw new IllegalArgumentException("Pay office not found: " + id);
        }
        payOfficeRepository.deleteById(id);
    }
}
