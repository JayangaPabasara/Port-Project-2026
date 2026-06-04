package com.targetbonus.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.targetbonus.model.LabourPayment;
import com.targetbonus.model.NonLabour;
import com.targetbonus.payload.dto.EmployeeReportDTO;
import com.targetbonus.payload.dto.MonthlyReportSummaryDTO;
import com.targetbonus.repository.LabourPaymentRepository;
import com.targetbonus.repository.NonLabourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private NonLabourRepository nonLabourRepository;

    @Autowired
    private LabourPaymentRepository labourPaymentRepository;

    public MonthlyReportSummaryDTO generateMonthlyReportData(int month, int year) {
        List<EmployeeReportDTO> employeeReports = new ArrayList<>();
        double grandTotal = 0.0;

        // Fetch Non-Labour records
        List<NonLabour> nonLabours = nonLabourRepository.findAll();
        for (NonLabour nl : nonLabours) {
            if (nl.getEntryDate() != null && 
                nl.getEntryDate().getMonthValue() == month && 
                nl.getEntryDate().getYear() == year) {
                
                // Finalize Slab 2 - ensure it's non-negative
                double finalSlab2 = Math.max(0, nl.getSlab2Bonus() != null ? nl.getSlab2Bonus() : 0.0);
                double slab1 = nl.getSlab1Bonus() != null ? nl.getSlab1Bonus() : 0.0;
                double finalTotal = slab1 + finalSlab2;
                
                EmployeeReportDTO dto = new EmployeeReportDTO();
                dto.setEmployeeId(nl.getEmployeeId());
                dto.setEmployeeName(nl.getEmployeeName());
                dto.setDesignation(nl.getRole());
                dto.setVesselNo(nl.getVessel() != null ? nl.getVessel().getVesselNumber() : "N/A");
                dto.setHoursWorked(nl.getHoursWorked());
                dto.setSlab1Payment(slab1);
                dto.setSlab2Payment(finalSlab2);
                dto.setFinalTotalPayment(finalTotal);
                dto.setType("Non-Labour");
                
                employeeReports.add(dto);
                grandTotal += finalTotal;
            }
        }

        // Fetch Labour Payment records
        List<LabourPayment> labourPayments = labourPaymentRepository.findAll();
        for (LabourPayment lp : labourPayments) {
            if (lp.getPaymentDate() != null && 
                lp.getPaymentDate().getMonthValue() == month && 
                lp.getPaymentDate().getYear() == year) {
                
                EmployeeReportDTO dto = new EmployeeReportDTO();
                dto.setEmployeeId(lp.getLabour().getEmployeeId());
                dto.setEmployeeName(lp.getLabour().getEmployeeName());
                dto.setDesignation(lp.getLabour().getRole() != null ? lp.getLabour().getRole() : "Labour");
                dto.setVesselNo(lp.getCargoCode() != null ? lp.getCargoCode() : "N/A");
                dto.setHoursWorked(0.0); // Labour doesn't track hours in payment
                dto.setSlab1Payment(0.0);
                dto.setSlab2Payment(0.0);
                dto.setFinalTotalPayment(lp.getAmount().doubleValue());
                dto.setType("Labour");
                
                employeeReports.add(dto);
                grandTotal += lp.getAmount().doubleValue();
            }
        }

        MonthlyReportSummaryDTO summary = new MonthlyReportSummaryDTO();
        summary.setMonth(month);
        summary.setYear(year);
        summary.setEmployees(employeeReports);
        summary.setGrandTotal(grandTotal);
        summary.setTotalEmployees(employeeReports.size());

        return summary;
    }

    public byte[] generateMonthlyReportPDF(int month, int year) throws Exception {
        MonthlyReportSummaryDTO reportData = generateMonthlyReportData(month, year);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Title
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        String reportTitle = "Monthly Bonus Report - " + 
            LocalDate.of(year, month, 1).format(monthFormatter);
        
        Paragraph title = new Paragraph(reportTitle)
            .setFontSize(18)
            .setBold()
            .setTextAlignment(TextAlignment.CENTER);
        document.add(title);
        
        document.add(new Paragraph("\n"));

        // Summary info
        document.add(new Paragraph("Total Employees: " + reportData.getTotalEmployees()));
        document.add(new Paragraph("Grand Total Payment: Rs. " + String.format("%.2f", reportData.getGrandTotal())));
        document.add(new Paragraph("\n"));

        // Table
        float[] columnWidths = {1, 2, 2, 2, 1.5f, 1.5f, 1.5f, 1.5f, 1};
        Table table = new Table(UnitValue.createPercentArray(columnWidths));
        table.setWidth(UnitValue.createPercentValue(100));

        // Header row
        String[] headers = {"Employee ID", "Name", "Designation", "Vessel No", "Hours", "Slab 1", "Slab 2", "Final Total", "Type"};
        for (String header : headers) {
            Cell headerCell = new Cell()
                .add(new Paragraph(header).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER);
            table.addHeaderCell(headerCell);
        }

        // Data rows
        for (EmployeeReportDTO emp : reportData.getEmployees()) {
            table.addCell(new Cell().add(new Paragraph(emp.getEmployeeId())));
            table.addCell(new Cell().add(new Paragraph(emp.getEmployeeName())));
            table.addCell(new Cell().add(new Paragraph(emp.getDesignation())));
            table.addCell(new Cell().add(new Paragraph(emp.getVesselNo())));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", emp.getHoursWorked()))).setTextAlignment(TextAlignment.RIGHT));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", emp.getSlab1Payment()))).setTextAlignment(TextAlignment.RIGHT));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", emp.getSlab2Payment()))).setTextAlignment(TextAlignment.RIGHT));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", emp.getFinalTotalPayment()))).setTextAlignment(TextAlignment.RIGHT));
            table.addCell(new Cell().add(new Paragraph(emp.getType())).setTextAlignment(TextAlignment.CENTER));
        }

        // Total row
        Cell totalLabelCell = new Cell(1, 7)
            .add(new Paragraph("GRAND TOTAL").setBold())
            .setBackgroundColor(ColorConstants.YELLOW)
            .setTextAlignment(TextAlignment.RIGHT);
        table.addCell(totalLabelCell);
        
        Cell totalValueCell = new Cell()
            .add(new Paragraph(String.format("Rs. %.2f", reportData.getGrandTotal())).setBold())
            .setBackgroundColor(ColorConstants.YELLOW)
            .setTextAlignment(TextAlignment.RIGHT);
        table.addCell(totalValueCell);
        
        table.addCell(new Cell().setBackgroundColor(ColorConstants.YELLOW));

        document.add(table);
        
        // Footer
        document.add(new Paragraph("\n\nGenerated on: " + LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
            .setFontSize(10)
            .setTextAlignment(TextAlignment.RIGHT));

        document.close();
        
        return baos.toByteArray();
    }
}
