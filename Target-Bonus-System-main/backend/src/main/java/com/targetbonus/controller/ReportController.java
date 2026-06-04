package com.targetbonus.controller;

import com.targetbonus.payload.dto.MonthlyReportSummaryDTO;
import com.targetbonus.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/monthly-final")
    public ResponseEntity<byte[]> getMonthlyFinalReport(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            byte[] pdfBytes = reportService.generateMonthlyReportPDF(month, year);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "Monthly_Bonus_Report_" + month + "_" + year + ".pdf");
            headers.setContentLength(pdfBytes.length);
            
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/monthly-preview")
    public ResponseEntity<MonthlyReportSummaryDTO> getMonthlyPreview(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            MonthlyReportSummaryDTO reportData = reportService.generateMonthlyReportData(month, year);
            return ResponseEntity.ok(reportData);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
