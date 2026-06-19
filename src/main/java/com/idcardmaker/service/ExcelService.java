package com.idcardmaker.service;

import com.idcardmaker.model.CardRecord;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ExcelService {

    public void exportEmptyTemplate(Path outputFile, List<String> headers) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("ID Cards");
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                headerRow.createCell(i, CellType.STRING).setCellValue(headers.get(i));
                sheet.setColumnWidth(i, 24 * 256);
            }
            try (OutputStream outputStream = Files.newOutputStream(outputFile)) {
                workbook.write(outputStream);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to export spreadsheet template", ex);
        }
    }

    public ObservableList<CardRecord> importRecords(Path workbookFile) {
        try (InputStream inputStream = Files.newInputStream(workbookFile); Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) return FXCollections.observableArrayList();

            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(formatter.formatCellValue(cell).trim());
            }

            ObservableList<CardRecord> records = FXCollections.observableArrayList();
            for (int rowIndex = headerRow.getRowNum() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, formatter)) continue;

                CardRecord record = new CardRecord();
                for (int col = 0; col < headers.size(); col++) {
                    String header = headers.get(col);
                    if (header.isBlank()) continue;
                    Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
                    record.setField(header, value);
                }
                records.add(record);
            }
            return records;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to import spreadsheet records", ex);
        }
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).trim().isBlank()) return false;
        }
        return true;
    }
}
