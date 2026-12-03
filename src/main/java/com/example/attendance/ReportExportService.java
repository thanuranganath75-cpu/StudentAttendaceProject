package com.example.attendance;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Phrase;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ReportExportService {

    private String safe(String value) {
        return value == null ? "" : value;
    }

    public byte[] excel(List<Student> students,
                        AttendanceService attendance) throws Exception {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Attendance Report");

            String[] headers = {
                "Student Name",
                "USN",
                "Branch",
                "Semester",
                "Total Days",
                "Present Days",
                "Absent Days",
                "Attendance %"
            };

            org.apache.poi.ss.usermodel.Row headerRow =
                    sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell =
                        headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowNumber = 1;

            for (Student student : students) {

                List<Attendance> records =
                        attendance.getStudentAttendance(student);

                long present = records.stream()
                        .filter(a -> "Present".equalsIgnoreCase(a.getStatus()))
                        .count();

                long absent = records.stream()
                        .filter(a -> "Absent".equalsIgnoreCase(a.getStatus()))
                        .count();

                double percentage = records.isEmpty()
                        ? 0
                        : present * 100.0 / records.size();

                org.apache.poi.ss.usermodel.Row row =
                        sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(safe(student.getName()));
                row.createCell(1).setCellValue(safe(student.getUsn()));
                row.createCell(2).setCellValue(safe(student.getBranch()));
                row.createCell(3).setCellValue(student.getSemester());
                row.createCell(4).setCellValue(records.size());
                row.createCell(5).setCellValue(present);
                row.createCell(6).setCellValue(absent);
                row.createCell(7).setCellValue(percentage);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(output);
            return output.toByteArray();
        }
    }

    public byte[] pdf(List<Student> students,
                      AttendanceService attendance) throws Exception {

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Document document = new Document(PageSize.A4.rotate());

            PdfWriter.getInstance(document, output);

            document.open();

            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 18);

            Font headerFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 9);

            document.add(new Paragraph(
                    "Student Attendance Management System",
                    titleFont));

            document.add(new Paragraph("Attendance summary by student"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(
                    new float[]{2, 2, 3, 1, 1, 1, 1, 1});

            table.setWidthPercentage(100);

            String[] headers = {
                "Name", "USN", "Branch", "Sem",
                "Total", "Present", "Absent", "%"
            };

            for (String header : headers) {
                table.addCell(new Phrase(header, headerFont));
            }

            for (Student student : students) {

                List<Attendance> records =
                        attendance.getStudentAttendance(student);

                long present = records.stream()
                        .filter(a -> "Present".equalsIgnoreCase(a.getStatus()))
                        .count();

                long absent = records.stream()
                        .filter(a -> "Absent".equalsIgnoreCase(a.getStatus()))
                        .count();

                double percentage = records.isEmpty()
                        ? 0
                        : present * 100.0 / records.size();

                table.addCell(safe(student.getName()));
                table.addCell(safe(student.getUsn()));
                table.addCell(safe(student.getBranch()));
                table.addCell(String.valueOf(student.getSemester()));
                table.addCell(String.valueOf(records.size()));
                table.addCell(String.valueOf(present));
                table.addCell(String.valueOf(absent));
                table.addCell(String.format("%.1f", percentage));
            }

            document.add(table);
            document.close();

            return output.toByteArray();
        }
    }
}