package com.targetbonus.payload.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeReportDTO {
    private String employeeId;
    private String employeeName;
    private String designation;
    private String vesselNo;
    private Double hoursWorked;
    private Double slab1Payment;
    private Double slab2Payment;
    private Double finalTotalPayment;
    private String type; // "Labour" or "Non-Labour"
}
