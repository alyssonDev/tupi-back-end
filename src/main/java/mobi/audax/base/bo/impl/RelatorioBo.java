/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletContext;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.dao.impl.RelatorioDao;
import mobi.audax.base.dto.ConsultaRelatorioDto;
import mobi.audax.base.dto.RelatorioPagamentoDto;
import mobi.audax.base.dto.RelatorioViagemDto;

@Service
public class RelatorioBo {

    @Autowired
    private RelatorioDao dao;

    public List<RelatorioViagemDto> listViagem(ConsultaRelatorioDto consultaRelatorio) {
        List<RelatorioViagemDto> viagens = new ArrayList<RelatorioViagemDto>();
        viagens = dao.listViagem(consultaRelatorio);
        return viagens;
    }

    public List<RelatorioPagamentoDto> listPagamento(ConsultaRelatorioDto consultaRelatorio) {
        List<RelatorioPagamentoDto> pagamentos = new ArrayList<>();
        pagamentos = dao.listPagamento(consultaRelatorio);
        return pagamentos;
    }

    public int maisPaginas(ConsultaRelatorioDto consultaRelatorio) {
        int viagensPaginas = dao.listViagemPaginas(consultaRelatorio);

        int pagentoPaginas = dao.listPagamentoPaginas(consultaRelatorio);
        return (viagensPaginas > pagentoPaginas ? viagensPaginas : pagentoPaginas) / 10;
    }

    public File gerarRelatorioViagem(ServletContext context, String id)
            throws FileNotFoundException, IOException, ParseException {
        RelatorioViagemDto list = dao.viagemRelatorio(id);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Viagem");

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerFont.setColor(IndexedColors.BLACK.getIndex());

        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        Row headerRow = sheet.createRow(0);
        int col = 0;
        for (String header : RelatorioViagemDto.exportDataHeader()) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(header);
            cell.setCellStyle(headerCellStyle);
            col++;
        }

        int rowNum = 1;

        Row row = sheet.createRow(rowNum++);
        col = 0;
        for (String data : list.exportData()) {
            row.createCell(col).setCellValue(data);
            col++;
        }

        // Redimensiona todas as colunas com base no seu conteúdo. | trick
        for (int i = 0; i < col; i++) {
            sheet.autoSizeColumn(i);
        }

        String temppath = context.getRealPath("/") + "temp/";
        File temp = new File(temppath);
        if (!temp.exists()) {
            temp.mkdirs();
        }
        File xlxs = new File(temp, "Pagamento.xlsx");
        try ( FileOutputStream fos = new FileOutputStream(xlxs)) {
            workbook.write(fos);
        }
        return xlxs;
    }

    public File gerarRelatorioPagamento(ServletContext context, String id)
            throws FileNotFoundException, IOException, ParseException {
        RelatorioPagamentoDto list = dao.pagamentoRelatorio(id);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Viagem");

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerFont.setColor(IndexedColors.BLACK.getIndex());

        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        Row headerRow = sheet.createRow(0);
        int col = 0;
        for (String header : RelatorioViagemDto.exportDataHeader()) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(header);
            cell.setCellStyle(headerCellStyle);
            col++;
        }

        int rowNum = 1;

        Row row = sheet.createRow(rowNum++);
        col = 0;
        for (String data : list.exportData()) {
            row.createCell(col).setCellValue(data);
            col++;
        }

        // Redimensiona todas as colunas com base no seu conteúdo. | trick
        for (int i = 0; i < col; i++) {
            sheet.autoSizeColumn(i);
        }

        String temppath = context.getRealPath("/") + "temp/";
        File temp = new File(temppath);
        if (!temp.exists()) {
            temp.mkdirs();
        }
        File xlxs = new File(temp, "Pagamento.xlsx");
        try ( FileOutputStream fos = new FileOutputStream(xlxs)) {
            workbook.write(fos);
        }
        return xlxs;
    }

}
