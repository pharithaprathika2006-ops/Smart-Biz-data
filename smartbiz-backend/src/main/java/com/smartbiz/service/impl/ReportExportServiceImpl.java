package com.smartbiz.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartbiz.entity.*;
import com.smartbiz.entity.enums.DealStage;
import com.smartbiz.exception.BadRequestException;
import com.smartbiz.repository.*;
import com.smartbiz.service.ReportExportService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportExportServiceImpl implements ReportExportService {

    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final DealRepository dealRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final LeadRepository leadRepository;

    public ReportExportServiceImpl(
        EmployeeRepository employeeRepository,
        CustomerRepository customerRepository,
        DealRepository dealRepository,
        ProjectRepository projectRepository,
        TaskRepository taskRepository,
        LeadRepository leadRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.dealRepository = dealRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.leadRepository = leadRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportReport(String module, String format, LocalDate startDate, LocalDate endDate, Long departmentId) {
        String normalizedModule = module == null ? "" : module.trim().toLowerCase();
        String normalizedFormat = format == null ? "pdf" : format.trim().toLowerCase();

        ReportTable table = buildReportTable(normalizedModule, startDate, endDate, departmentId);
        return switch (normalizedFormat) {
            case "pdf" -> generatePdf(table);
            case "excel", "xlsx" -> generateExcel(table);
            default -> throw new BadRequestException("Unsupported export format: " + format + ". Use pdf or excel.");
        };
    }

    private ReportTable buildReportTable(String module, LocalDate startDate, LocalDate endDate, Long departmentId) {
        List<String> headers;
        List<List<String>> rows = new ArrayList<>();
        String title;

        switch (module) {
            case "employees" -> {
                title = "SmartBiz Employee Directory Report";
                headers = List.of("Code", "Name", "Email", "Department", "Designation", "Joining Date", "Salary", "Status");
                for (Employee e : employeeRepository.findAll()) {
                    if (departmentId != null && !e.getDepartment().getId().equals(departmentId)) continue;
                    if (!withinDate(e.getJoiningDate(), startDate, endDate)) continue;
                    rows.add(List.of(
                        e.getEmployeeCode(), e.getFullName(), e.getEmail(),
                        e.getDepartment().getName(), e.getDesignation(),
                        String.valueOf(e.getJoiningDate()), String.valueOf(e.getSalary()), e.getStatus().name()
                    ));
                }
            }
            case "customers" -> {
                title = "SmartBiz Customer CRM Report";
                headers = List.of("Code", "Customer", "Email", "Company", "Type", "Status", "Account Manager");
                for (Customer c : customerRepository.findAll()) {
                    if (!withinDate(c.getCreatedAt().toLocalDate(), startDate, endDate)) continue;
                    rows.add(List.of(
                        c.getCustomerCode(), c.getCustomerName(), c.getEmail(),
                        safe(c.getCompanyName()), c.getCustomerType().name(), c.getStatus().name(),
                        c.getAccountManager() != null ? c.getAccountManager().getFullName() : "Unassigned"
                    ));
                }
            }
            case "sales", "deals" -> {
                title = "SmartBiz Sales & Deals Report";
                headers = List.of("Deal Code", "Title", "Customer", "Sales Rep", "Stage", "Deal Value", "Expected Close");
                for (Deal d : dealRepository.findAll()) {
                    if (departmentId != null && !d.getSalesRep().getDepartment().getId().equals(departmentId)) continue;
                    if (!withinDate(d.getCreatedAt().toLocalDate(), startDate, endDate)) continue;
                    rows.add(List.of(
                        d.getDealCode(), d.getTitle(), d.getCustomer().getCustomerName(),
                        d.getSalesRep().getFullName(), d.getStage().name(),
                        String.valueOf(d.getDealValue()), safe(d.getExpectedCloseDate())
                    ));
                }
            }
            case "revenue" -> {
                title = "SmartBiz Recognized Revenue Report (WON Deals Only)";
                headers = List.of("Deal Code", "Title", "Customer", "Sales Rep", "Closed Date", "Recognized Revenue");
                for (Deal d : dealRepository.findAll()) {
                    if (d.getStage() != DealStage.WON) continue;
                    if (departmentId != null && !d.getSalesRep().getDepartment().getId().equals(departmentId)) continue;
                    LocalDate refDate = d.getClosedAt() != null ? d.getClosedAt().toLocalDate() : d.getUpdatedAt().toLocalDate();
                    if (!withinDate(refDate, startDate, endDate)) continue;
                    rows.add(List.of(
                        d.getDealCode(), d.getTitle(), d.getCustomer().getCustomerName(),
                        d.getSalesRep().getFullName(), String.valueOf(refDate), String.valueOf(d.getDealValue())
                    ));
                }
            }
            case "projects" -> {
                title = "SmartBiz Project Portfolio Report";
                headers = List.of("Code", "Project Name", "Manager", "Start Date", "End Date", "Progress %", "Status");
                for (Project p : projectRepository.findAll()) {
                    if (departmentId != null && !p.getManager().getDepartment().getId().equals(departmentId)) continue;
                    if (!withinDate(p.getStartDate(), startDate, endDate)) continue;
                    rows.add(List.of(
                        p.getProjectCode(), p.getName(), p.getManager().getFullName(),
                        String.valueOf(p.getStartDate()), safe(p.getEndDate()),
                        p.getCompletionPercentage() + "%", p.getStatus().name()
                    ));
                }
            }
            case "tasks" -> {
                title = "SmartBiz Task Execution Report";
                headers = List.of("Code", "Title", "Project", "Assignee", "Priority", "Status", "Due Date");
                for (Task t : taskRepository.findAll()) {
                    if (departmentId != null && !t.getAssignedTo().getDepartment().getId().equals(departmentId)) continue;
                    if (!withinDate(t.getDueDate(), startDate, endDate)) continue;
                    rows.add(List.of(
                        t.getTaskCode(), t.getTitle(), t.getProject().getName(),
                        t.getAssignedTo().getFullName(), t.getPriority().name(),
                        t.getStatus().name(), String.valueOf(t.getDueDate())
                    ));
                }
            }
            case "leads" -> {
                title = "SmartBiz Lead Pipeline Report";
                headers = List.of("Lead Name", "Email", "Company", "Source", "Status", "Priority", "Score");
                for (Lead l : leadRepository.findAll()) {
                    if (!withinDate(l.getCreatedAt().toLocalDate(), startDate, endDate)) continue;
                    rows.add(List.of(
                        l.getLeadName(), l.getEmail(), safe(l.getCompanyName()),
                        l.getSource(), l.getStatus().name(), l.getPriority().name(),
                        l.getTotalScore() + "/100"
                    ));
                }
            }
            default -> throw new BadRequestException("Unsupported report module: " + module);
        }

        return new ReportTable(title, headers, rows);
    }

    private boolean withinDate(LocalDate date, LocalDate start, LocalDate end) {
        if (date == null) return true;
        if (start != null && date.isBefore(start)) return false;
        if (end != null && date.isAfter(end)) return false;
        return true;
    }

    private String safe(Object obj) {
        return obj != null ? obj.toString() : "-";
    }

    private byte[] generatePdf(ReportTable tableData) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 32, 28);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(15, 23, 42));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(100, 116, 139));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(30, 41, 59));

            Paragraph title = new Paragraph(tableData.title(), titleFont);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph meta = new Paragraph("Generated on " + LocalDate.now() + " · Rows: " + tableData.rows().size(), subFont);
            meta.setSpacingAfter(14);
            doc.add(meta);

            PdfPTable pdfTable = new PdfPTable(tableData.headers().size());
            pdfTable.setWidthPercentage(100);

            for (String h : tableData.headers()) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(37, 99, 235));
                cell.setPadding(7);
                pdfTable.addCell(cell);
            }

            for (List<String> row : tableData.rows()) {
                for (String val : row) {
                    PdfPCell cell = new PdfPCell(new Phrase(val, cellFont));
                    cell.setPadding(6);
                    pdfTable.addCell(cell);
                }
            }

            doc.add(pdfTable);
            doc.close();
            return out.toByteArray();
        } catch (DocumentException | IOException ex) {
            throw new IllegalStateException("Failed to generate PDF report", ex);
        }
    }

    private byte[] generateExcel(ReportTable tableData) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Report");
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < tableData.headers().size(); i++) {
                headerRow.createCell(i).setCellValue(tableData.headers().get(i));
            }
            for (int r = 0; r < tableData.rows().size(); r++) {
                Row row = sheet.createRow(r + 1);
                List<String> vals = tableData.rows().get(r);
                for (int c = 0; c < vals.size(); c++) {
                    row.createCell(c).setCellValue(vals.get(c));
                }
            }
            for (int i = 0; i < tableData.headers().size(); i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate Excel report", ex);
        }
    }

    private record ReportTable(String title, List<String> headers, List<List<String>> rows) {}
}
