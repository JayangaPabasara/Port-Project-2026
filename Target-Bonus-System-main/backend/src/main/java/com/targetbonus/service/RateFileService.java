package com.targetbonus.service;

import com.targetbonus.model.RateFile;
import com.targetbonus.repository.RateFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RateFileService {

    @Autowired
    private RateFileRepository rateFileRepository;

    public List<RateFile> getAllRates() {
        return rateFileRepository.findAll();
    }

    public Optional<RateFile> getRateByCargoCode(Integer cargoCode) {
        return rateFileRepository.findById(cargoCode);
    }

    public RateFile createRate(RateFile rate) {
        if (rateFileRepository.existsById(rate.getCargoCode())) {
            throw new IllegalArgumentException("Cargo code already exists: " + rate.getCargoCode());
        }
        return rateFileRepository.save(rate);
    }

    public RateFile updateRate(Integer cargoCode, RateFile updated) {
        RateFile rate = rateFileRepository.findById(cargoCode)
                .orElseThrow(() -> new IllegalArgumentException("Rate file not found: " + cargoCode));
        rate.setCargoDetails(updated.getCargoDetails());
        rate.setTarget1(updated.getTarget1());
        rate.setTarget2(updated.getTarget2());
        return rateFileRepository.save(rate);
    }

    public void deleteRate(Integer cargoCode) {
        if (!rateFileRepository.existsById(cargoCode)) {
            throw new IllegalArgumentException("Rate file not found: " + cargoCode);
        }
        rateFileRepository.deleteById(cargoCode);
    }
}
