package com.targetbonus.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.targetbonus.model.WorkLog;
import com.targetbonus.repository.WorkLogRepository;

@Service
public class WorkLogService {

    @Autowired
    private WorkLogRepository workLogRepository;

    public WorkLog save(WorkLog workLog) {
        return workLogRepository.save(workLog);
    }

    public java.util.Optional<WorkLog> findById(Long id) {
        return workLogRepository.findById(id);
    }

    public void deleteById(Long id) {
        if (!workLogRepository.existsById(id)) {
            throw new IllegalArgumentException("WorkLog not found: " + id);
        }
        workLogRepository.deleteById(id);
    }

    public List<WorkLog> findByVesselAndDateBetween(String vesselNumber, LocalDate start, LocalDate end) {
        return workLogRepository.findByVessel_VesselNumberAndDateBetween(vesselNumber, start, end);
    }

    public Map<String, Aggregated> aggregateByEmployeeForVessel(String vesselNumber, LocalDate start, LocalDate end) {
        List<WorkLog> logs = findByVesselAndDateBetween(vesselNumber, start, end);
        Map<String, Aggregated> map = new HashMap<>();
        for (WorkLog w : logs) {
            String empId = w.getLabour().getEmployeeId();
            Aggregated agg = map.getOrDefault(empId, new Aggregated(BigDecimal.ZERO, BigDecimal.ZERO));
            BigDecimal hours = agg.totalHours.add(w.getWorkingHours());
            BigDecimal tons = agg.totalTonnage.add(w.getCargoTonnage());
            map.put(empId, new Aggregated(hours, tons));
        }
        return map;
    }

    public static class Aggregated {
        public final BigDecimal totalHours;
        public final BigDecimal totalTonnage;

        public Aggregated(BigDecimal totalHours, BigDecimal totalTonnage) {
            this.totalHours = totalHours;
            this.totalTonnage = totalTonnage;
        }
    }
}
