package com.cafeteria.cafeteria.view;

import com.cafeteria.cafeteria.model.Clientes;
import com.cafeteria.cafeteria.repository.ClientesRepository;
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
public class ClientesView
{
    @Autowired
    ClientesRepository clientesRepository;

    @GetMapping("/view/clientes")
    public String lista(Model model){
        model.addAttribute("clientes", clientesRepository.findAll());
        return "clientes";
    }

    @GetMapping("/view/clientes/form")
    public String form(Model model){
        model.addAttribute("clientes", new Clientes());
        return "clientesForm";
    }

    @PostMapping("/view/clientes/save")
    public String save(@ModelAttribute Clientes clientes, RedirectAttributes ra){
        clientesRepository.save(clientes);
        ra.addFlashAttribute("message", "Cleinte guardado correctamente");
        return "redirect:/view/clientes";
    }

    @GetMapping("/view/clientes/edit/{id}")
    public String edit(@PathVariable Long id, Model model){
        Clientes clientes = clientesRepository.findById(id).orElse(null);
        model.addAttribute("clientes", clientes);
        return "clientesForm";
    }

    @PostMapping("/view/clientes/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra){
        clientesRepository.deleteById(id);
        ra.addFlashAttribute("message", "Cleinte eliminado correctamente");
        return "redirect:/view/clientes";
    }

    @GetMapping("/view/clientes/pdf")
    public void exportarPDF(HttpServletResponse response)  throws Exception {

        response.setContentType("application/pdf");

        response.setHeader("Content-Disposition", "attachment; filename=Listado de clientes.pdf");

        List<Clientes> clientesList = clientesRepository.findAll();

        Document document = new Document();

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        document.add(new Paragraph("Listado de clientes"));
        document.add(new Paragraph(""));

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        table.addCell(new Paragraph("ID Cliente"));
        table.addCell(new Paragraph("Nombre"));
        table.addCell(new Paragraph("Cedula"));
        table.addCell(new Paragraph("Correo"));
        table.addCell(new Paragraph("Edad"));
        table.addCell(new Paragraph("Clasificación"));


        for (Clientes clientes : clientesList) {
            table.addCell(clientes.getId_clientes().toString());
            table.addCell(clientes.getNombre());
            table.addCell(clientes.getCedula());
            table.addCell(clientes.getCorreo());
            table.addCell(clientes.getEdad().toString());
            table.addCell(clientes.getClasificacion());
        }

        document.add(table);
        document.close();
    }

    @GetMapping("/view/clientes/excel")
    public void exportarExcel(HttpServletResponse response)  throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader("Content-Disposition", "attachment; filename=Listado de clientes.xlsx");

        List<Clientes> clientesList = clientesRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Clientes");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("ID Cliente");
        headerRow.createCell(1).setCellValue("Nombre");
        headerRow.createCell(2).setCellValue("Cedula");
        headerRow.createCell(3).setCellValue("Correo");
        headerRow.createCell(4).setCellValue("Edad");
        headerRow.createCell(5).setCellValue("Clasificacion");

        int rowNum = 1;
        for (Clientes clientes : clientesList) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(clientes.getId_clientes().toString());
            row.createCell(1).setCellValue(clientes.getNombre());
            row.createCell(2).setCellValue(clientes.getCedula());
            row.createCell(3).setCellValue(clientes.getCorreo());
            row.createCell(4).setCellValue(clientes.getEdad());
            row.createCell(5).setCellValue(clientes.getClasificacion());
        }

        for (int i = 0; i < 6; i++){
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
