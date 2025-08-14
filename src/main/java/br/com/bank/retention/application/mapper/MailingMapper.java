package br.com.bank.retention.application.mapper;

import br.com.bank.retention.application.controller.dto.MailingDTO;
import br.com.bank.retention.domain.entity.Mailing;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.mapstruct.Mapper;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;

@Mapper(componentModel = "spring")
public interface MailingMapper {

    Mailing toEntity(MailingDTO dto);

    default List<MailingDTO> toDto(InputStream inputStream) {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            if (isEmptySheet(rowIterator)) {
                return List.of();
            }

            Map<Integer, String> headerMap = readHeader(rowIterator);
            Map<String, Field> fieldMap = readFieldJsonProperty();

            return readRowData(rowIterator, headerMap, fieldMap);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<MailingDTO> readRowData(Iterator<Row> rowIterator, Map<Integer, String> headerMap, Map<String, Field> fieldMap) {
        List<MailingDTO> listDto = new ArrayList<>();

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            try {
                var dto = new MailingDTO();

                for (Cell cell : row) {
                    String headerName = headerMap.get(cell.getColumnIndex());
                    Field field = fieldMap.get(headerName);

                    setValueByTypeValue(dto, field, cell);
                }

                listDto.add(dto);
            } catch (Exception e) {
                throw new RuntimeException("Erro ao mapear linha para DTO", e);
            }
        }

        return listDto;
    }

    private void setValueByTypeValue(MailingDTO dto, Field field, Cell cell) {
        try {
            if (field != null) {
                field.setAccessible(true);

                switch (cell.getCellType()) {
                    case STRING -> field.set(dto, cell.getStringCellValue());
                    case BOOLEAN -> field.set(dto, cell.getBooleanCellValue());
                    case NUMERIC -> {
                        switch (field.getType().getSimpleName()) {
                            case "Long", "long" -> field.set(dto, (long) cell.getNumericCellValue());
                            case "Integer", "int" -> field.set(dto, (int) cell.getNumericCellValue());
                            case "Double", "double" -> field.set(dto, cell.getNumericCellValue());
                            case "Float", "float" -> field.set(dto, (float) cell.getNumericCellValue());
                            case "BigDecimal" -> field.set(dto, BigDecimal.valueOf(cell.getNumericCellValue()));
                            case "Boolean", "boolean" -> field.set(dto, cell.getBooleanCellValue());
                            default -> field.set(dto, String.valueOf(cell.getNumericCellValue()));
                        }
                    }
                    default -> field.set(dto, null);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Map<String, Field> readFieldJsonProperty() {
        Map<String, Field> fieldMap = new HashMap<>();

        for (Field field : MailingDTO.class.getDeclaredFields()) {
            JsonProperty jsonProp = field.getAnnotation(JsonProperty.class);

            if (jsonProp != null) {
                fieldMap.put(jsonProp.value(), field);
            }
        }

        return fieldMap;
    }

    private Map<Integer, String> readHeader(Iterator<Row> rowIterator) {
        Map<Integer, String> headerMap = new HashMap<>();

        for (Cell cell : rowIterator.next()) {
            headerMap.put(cell.getColumnIndex(), cell.getStringCellValue().trim());
        }

        return headerMap;
    }

    private boolean isEmptySheet(Iterator<Row> rowIterator) {
        return !rowIterator.hasNext();
    }
}