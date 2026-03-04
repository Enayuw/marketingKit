package com.marketingkit.linkgo.infrastructure.util;

import com.google.common.annotations.VisibleForTesting;
import com.marketingkit.linkgo.domain.location.dto.CountryReferenceDTO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.abs;

/**
 * Parse country reference Excel, extract: englishName, countryCode, chineseName
 */
@VisibleForTesting
public final class CountryReferenceExcelParser {

    private static final String HEADER_ENGLISH = "englishName";
    private static final String HEADER_CODE = "countryCode";
    private static final String HEADER_CHINESE = "chineseName";

    private CountryReferenceExcelParser() {
    }

    /**
     * Parse object list from uploaded Excel file
     *
     * @param file Country reference table Excel file
     * @return Row data list, excluding header
     */
    public static List<CountryReferenceDTO> parse(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            return new ArrayList<>();
        }
        try (InputStream is = file.getInputStream();
             XSSFWorkbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            return parseSheet(sheet);
        }
    }

    /**
     * Parse from local file input stream (for testing or direct path specification)
     */
    public static List<CountryReferenceDTO> parse(InputStream inputStream) throws Exception {
        if (inputStream == null) {
            return new ArrayList<>();
        }
        try (XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            return parseSheet(sheet);
        }
    }

    private static List<CountryReferenceDTO> parseSheet(Sheet sheet) {
        List<CountryReferenceDTO> list = new ArrayList<>();
        int lastRowNum = sheet.getLastRowNum();
        if (lastRowNum < 1) {
            return list;
        }
        Row headerRow = sheet.getRow(0);
        int colEnglish = findColumnIndex(headerRow, HEADER_ENGLISH);
        int colCode = findColumnIndex(headerRow, HEADER_CODE);
        int colChinese = findColumnIndex(headerRow, HEADER_CHINESE);
        if (colEnglish < 0 || colCode < 0 || colChinese < 0) {
            return list;
        }
        for (int i = 1; i <= lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            String englishName = getCellString(row.getCell(colEnglish));
            String countryCode = getCellString(row.getCell(colCode));
            String chineseName = getCellString(row.getCell(colChinese));
            if (englishName.isEmpty() && countryCode.isEmpty() && chineseName.isEmpty()) {
                continue;
            }
            list.add(new CountryReferenceDTO(englishName, countryCode, chineseName));
        }
        return list;
    }

    private static int findColumnIndex(Row headerRow, String keyword) {
        if (headerRow == null || keyword == null) {
            return -1;
        }
        for (int i = 0; i < 100; i++) {
            Cell cell = headerRow.getCell(i);
            String value = getCellString(cell);
            if (value != null && value.contains(keyword)) {
                return i;
            }
        }
        return -1;
    }

    private static String getCellString(Cell cell) {
        if (cell == null) {
            return "";
        }
        CellType type = cell.getCellType();
        if (type == CellType.STRING) {
            return nullToEmpty(cell.getStringCellValue());
        }
        if (type == CellType.NUMERIC) {
            double n = cell.getNumericCellValue();
            if (abs(Math.floor(n) - n) < 1e-9) {
                return String.valueOf((long) n);
            }
            return String.valueOf(n);
        }
        if (type == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }
        if (type == CellType.FORMULA) {
            try {
                return nullToEmpty(cell.getStringCellValue());
            } catch (Exception e) {
                return String.valueOf(cell.getNumericCellValue());
            }
        }
        return "";
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
