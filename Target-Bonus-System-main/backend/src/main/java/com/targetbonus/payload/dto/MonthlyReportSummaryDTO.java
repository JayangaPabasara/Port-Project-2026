package com.targetbonus.payload.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyReportSummaryDTO {
    private int month;
    private int year;
    private List<EmployeeReportDTO> employees;
    private Double grandTotal;
    private Integer totalEmployees;
}
