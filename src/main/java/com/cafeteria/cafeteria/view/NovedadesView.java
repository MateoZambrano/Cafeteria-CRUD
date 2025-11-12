package com.cafeteria.cafeteria.view;

import com.cafeteria.cafeteria.model.Novedades;
import com.cafeteria.cafeteria.repository.NovedadesRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class NovedadesView {

    @Autowired
    NovedadesRepository novedadesRepository;

    @GetMapping("/view/novedades")
    public String lista(Model model) {
        model.addAttribute("novedades", novedadesRepository.findAll());
        return "novedades";
    }

    @GetMapping("/view/novedades/form")
    public String from(Model model) {
        model.addAttribute("novedades", new Novedades());
        return "novedadesForm";
    }

    @PostMapping("/view/novedades/save")
    public String save(@ModelAttribute Novedades novedades, RedirectAttributes ra){
        novedadesRepository.save(novedades);
        ra.addFlashAttribute("message", "Novedad guardado exitosamente");
        return "redirect:/view/novedades";
    }

    @GetMapping("/view/novedades/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Novedades novedades = novedadesRepository.findById(id).orElse(null);
        model.addAttribute("novedades", novedades);
        return "novedadesForm";
    }

    @PostMapping("/view/novedades/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra){
        novedadesRepository.deleteById(id);
        ra.addFlashAttribute("message", "Novedad eliminado exitosamente");
        return "redirect:/view/novedades";
    }

    @GetMapping("/view/novedades/pdf")
    public void exportarPDF(HttpServletResponse response) throws Exception {
        response.setContentType("application/pdf");

        response.setHeader("Content-Disposition", "attachment; filename=Lista de novedades.pdf");

        List<Novedades> novedadesList = novedadesRepository.findAll();

        Document document = new Document();

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        document.add(new Paragraph("Lista de novedades"));
        document.add(new Paragraph(""));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        table.addCell(new Paragraph("ID Novedad"));
        table.addCell(new Paragraph("Descripcion"));
        table.addCell(new Paragraph("Importancia"));
        table.addCell(new Paragraph("Cliente"));

        for (Novedades novedades : novedadesList) {
            table.addCell(novedades.getId_novedades().toString());
            table.addCell(novedades.getDescripcion());
            table.addCell(novedades.getImportancia().toString());
            table.addCell(novedades.getCliente().getNombre());
        }

        document.add(table);
        document.close();
    }

    @GetMapping("/view/novedades/excel")
    public void exportarExcel(HttpServletResponse response) throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader("Content-Disposition", "attachment; filename=Lista de Novedades.xlsx");

        List<Novedades> novedadesList = novedadesRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Novedades");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("ID Novedad");
        headerRow.createCell(1).setCellValue("Descripcion");
        headerRow.createCell(2).setCellValue("Importancia");
        headerRow.createCell(3).setCellValue("Cliente");

        int rowNum = 1;
        for (Novedades novedades : novedadesList) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(novedades.getId_novedades().toString());
            row.createCell(1).setCellValue(novedades.getDescripcion());
            row.createCell(2).setCellValue(novedades.getImportancia().toString());
            row.createCell(3).setCellValue(novedades.getCliente().getNombre());
        }

        for (int i = 0; i < 4; i++){
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
