package kr.arescom.landing.advance.admin.mng.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.arescom.landing.advance.adhrnc.vo.AdvanceAdhrncVO;
import kr.arescom.landing.advance.admin.mng.dto.ExcelColumnDto;
import kr.arescom.landing.advance.admin.mng.mapper.AdhrncMngMapper;
import kr.arescom.landing.advance.admin.mng.vo.AdhrncMngListResponseVO;
import kr.arescom.landing.advance.admin.mng.vo.AdhrncMngSearchVO;
import kr.arescom.landing.advance.admin.mng.vo.AdhrncMngSummaryVO;
import kr.arescom.landing.core.config.LandingProperties;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdhrncMngService {

    private final AdhrncMngMapper adhrncMngMapper;
    private final LandingProperties landingProperties;

    // 행사 ID는 화면 값이 아니라 설정값(landing.event-id) 사용
    private void applyEventId(AdvanceAdhrncVO vo) {
        vo.setEventId(String.valueOf(landingProperties.requireEventId()));
    }

    // 신청자 목록 조회
    public AdhrncMngListResponseVO selectAdhrncMngList(AdhrncMngSearchVO searchVO) {

        validateSearch(searchVO);

        AdhrncMngListResponseVO responseVO = new AdhrncMngListResponseVO();

        responseVO.setList(adhrncMngMapper.selectAdhrncMngList(searchVO));
        responseVO.setTotalCount(adhrncMngMapper.selectAdhrncMngCount(searchVO));

        return responseVO;
    }

    // 대시보드 통계 조회
    public AdhrncMngSummaryVO selectAdhrncMngSummary() {
        return adhrncMngMapper.selectAdhrncMngSummary(landingProperties.requireEventId());
    }

    // 신청자 등록
    @Transactional
    public int insertAdhrncMng(AdvanceAdhrncVO adhrncVO) {

//        validateAdhrnc(adhrncVO);

        applyEventId(adhrncVO);
        return adhrncMngMapper.insertAdhrncMng(adhrncVO);
    }

    // 신청자 수정
    @Transactional
    public int updateAdhrncMng(AdvanceAdhrncVO adhrncVO) {

        if (adhrncVO.getAdhrncNo() == null) {
            throw new IllegalArgumentException("신청자 번호가 없습니다.");
        }

//        validateAdhrnc(adhrncVO);

        applyEventId(adhrncVO);
        int result = adhrncMngMapper.updateAdhrncMng(adhrncVO);

        if (result == 0) {
            throw new IllegalArgumentException("수정할 신청자 정보가 없습니다.");
        }
        
        return result;
    }

    // 신청자 삭제
    @Transactional
    public int deleteAdhrncMng(AdvanceAdhrncVO vo) {

        if (vo == null || vo.getAdhrncNo() == null) {
            throw new IllegalArgumentException("신청자 번호가 없습니다.");
        }

        applyEventId(vo);
        int result = adhrncMngMapper.deleteAdhrncMng(vo);

        if (result == 0) {
            throw new IllegalArgumentException("삭제할 신청자 정보가 없습니다.");
        }
        return result;
    }

 // 엑셀 다운로드 허용 컬럼
    private static final Set<String> ALLOWED_COLUMNS = Set.of(
        "REG_DT",
        "ADHRNC_NM",
        "MOBLPHON",
        "EMAIL",
        "CUST_NM_01",
        "CUST_NM_02",
        "CUST_NM_03",
        "CUST_NM_04",
        "CUST_NM_05",
        "CUST_NM_06",
        "CUST_NM_07",
        "CUST_NM_08",
        "CUST_NM_09",
        "CUST_NM_10",
        "CUST_NM_11",
        "CUST_NM_12",
        "CUST_NM_13",
        "CUST_NM_14",
        "CUST_NM_15"
    );

    // 엑셀 컬럼 검증
    private void validateExcelColumns(List<ExcelColumnDto> columns) {

        if (columns == null || columns.isEmpty()) {
            throw new IllegalArgumentException("엑셀 컬럼 정보가 없습니다.");
        }

        for (ExcelColumnDto column : columns) {

            String columnName = column.getColumnName();

            if (columnName == null ||
                    !ALLOWED_COLUMNS.contains(columnName)) {
                throw new IllegalArgumentException(
                    "허용되지 않은 엑셀 컬럼입니다: " + columnName
                );
            }

            if (column.getHeaderName() == null ||
                    column.getHeaderName().isBlank()) {
                throw new IllegalArgumentException("엑셀 헤더명이 없습니다.");
            }
        }
    }


    // 엑셀 다운로드
    public byte[] selectAdhrncMngExcel(
            AdhrncMngSearchVO searchVO,
            List<ExcelColumnDto> columns
    ) throws IOException {

        validateSearch(searchVO);

        // 컬럼 검증
        validateExcelColumns(columns);

        // 쿼리용 DB 컬럼명 추출
        List<String> queryColumns = columns.stream()
            .map(ExcelColumnDto::getColumnName)
            .toList();

        // 엑셀은 페이징 없이 검색 조건에 해당하는 전체 데이터 조회
        List<Map<String, Object>> list =
            adhrncMngMapper.selectAdhrncMngExcelList(
                searchVO,
                queryColumns
            );

        try (
            Workbook workbook = new XSSFWorkbook();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()
        ) {

            Sheet sheet = workbook.createSheet("신청자 목록");

            // ==============================
            // 헤더 스타일
            // ==============================
            XSSFCellStyle headerStyle =
                (XSSFCellStyle) workbook.createCellStyle();

            headerStyle.setFillForegroundColor(
                new XSSFColor(
                    new java.awt.Color(241, 245, 249),
                    new DefaultIndexedColorMap()
                )
            );

            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // 테두리
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // 가운데 정렬
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // 헤더 폰트
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontName("맑은 고딕");
            headerFont.setFontHeightInPoints((short) 10);

            headerStyle.setFont(headerFont);

            // ==============================
            // 데이터 스타일
            // ==============================
            CellStyle dataStyle = workbook.createCellStyle();

            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Font dataFont = workbook.createFont();
            dataFont.setFontName("맑은 고딕");
            dataFont.setFontHeightInPoints((short) 10);

            dataStyle.setFont(dataFont);

            // ==============================
            // 헤더 생성
            // ==============================
            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(25);

            // 번호는 고정
            Cell numberHeader = headerRow.createCell(0);
            numberHeader.setCellValue("번호");
            numberHeader.setCellStyle(headerStyle);

            // 전달받은 엑셀 헤더
            for (int i = 0; i < columns.size(); i++) {

                Cell cell = headerRow.createCell(i + 1);

                cell.setCellValue(columns.get(i).getHeaderName());
                cell.setCellStyle(headerStyle);
            }

            // ==============================
            // 데이터 생성
            // ==============================
            int rowNum = 1;

            for (Map<String, Object> data : list) {

                Row row = sheet.createRow(rowNum);

                // 순번
                Cell numberCell = row.createCell(0);
                numberCell.setCellValue(rowNum);
                numberCell.setCellStyle(dataStyle);

                // 데이터
                for (int i = 0; i < columns.size(); i++) {

                    String columnName = columns.get(i).getColumnName();

                    Cell cell = row.createCell(i + 1);

                    Object value = getColumnValue(data, columnName);

                    cell.setCellValue(formatExcelValue(columnName, value));

                    cell.setCellStyle(dataStyle);
                }

                rowNum++;
            }

            // ==============================
            // 열 너비 자동 조정
            // ==============================
            int totalColumns = columns.size() + 1;

            for (int i = 0; i < totalColumns; i++) {

                sheet.autoSizeColumn(i);

                // 자동 조정 후 여유 너비 추가
                int width = sheet.getColumnWidth(i) + 512;

                // 엑셀 최대 열 너비 제한
                sheet.setColumnWidth(
                    i,
                    Math.min(width, 255 * 256)
                );
            }

            // 파일 작성
            workbook.write(outputStream);

            return outputStream.toByteArray();
        }
    }


    // 엑셀 신청일시 표기 (예: 2026.12.05 15:34:13)
    private static final DateTimeFormatter EXCEL_DATE_FORMAT =
        DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");

    // 엑셀 셀 값 표기: 신청일시는 날짜 형식, 연락처는 하이픈
    static String formatExcelValue(String columnName, Object value) {

        if (value == null) {
            return "";
        }

        if ("REG_DT".equalsIgnoreCase(columnName)) {
            return formatDateTime(value);
        }

        if ("MOBLPHON".equalsIgnoreCase(columnName)) {
            return formatPhone(value.toString());
        }

        return value.toString();
    }

    private static String formatDateTime(Object value) {

        LocalDateTime dateTime = switch (value) {
            case LocalDateTime ldt -> ldt;
            case java.sql.Timestamp ts -> ts.toLocalDateTime();
            case java.util.Date date -> new java.sql.Timestamp(date.getTime()).toLocalDateTime();
            default -> {
                // 문자열(2026-12-05 15:34:13 / 2026-12-05T15:34:13)
                String text = value.toString().trim().replace(' ', 'T');
                try {
                    yield LocalDateTime.parse(text.length() > 19 ? text.substring(0, 19) : text);
                } catch (RuntimeException e) {
                    yield null;
                }
            }
        };

        return dateTime == null ? value.toString() : dateTime.format(EXCEL_DATE_FORMAT);
    }

    // 01012345678 → 010-1234-5678, 0212345678 → 02-1234-5678 (형식이 다르면 그대로)
    static String formatPhone(String phone) {

        String digits = phone.replaceAll("\\D", "");

        if (digits.startsWith("02")) {
            if (digits.length() == 9) {
                return digits.replaceFirst("(\\d{2})(\\d{3})(\\d{4})", "$1-$2-$3");
            }
            if (digits.length() == 10) {
                return digits.replaceFirst("(\\d{2})(\\d{4})(\\d{4})", "$1-$2-$3");
            }
        } else if (digits.length() == 10) {
            return digits.replaceFirst("(\\d{3})(\\d{3})(\\d{4})", "$1-$2-$3");
        } else if (digits.length() == 11) {
            return digits.replaceFirst("(\\d{3})(\\d{4})(\\d{4})", "$1-$2-$3");
        }

        return phone;
    }

    // Map 컬럼명 대소문자 대응
    private Object getColumnValue(
            Map<String, Object> data,
            String columnName
    ) {

        for (Map.Entry<String, Object> entry : data.entrySet()) {

            if (entry.getKey().equalsIgnoreCase(columnName)) {
                return entry.getValue();
            }
        }

        return null;
    }

//    private void validateAdhrnc(AdvanceAdhrncVO adhrncVO) {
//
//        if (adhrncVO == null) {
//            throw new IllegalArgumentException("신청자 정보가 없습니다.");
//        }
//
//        if (isBlank(adhrncVO.getAdhrncNm())) {
//            throw new IllegalArgumentException("성명을 입력해 주세요.");
//        }
//
//        if (isBlank(adhrncVO.getMoblphon())) {
//            throw new IllegalArgumentException("연락처를 입력해 주세요.");
//        }
//
//        if (isBlank(adhrncVO.getCustNm01())) {
//            throw new IllegalArgumentException("소속을 입력해 주세요.");
//        }
//    }

    private void validateSearch(AdhrncMngSearchVO searchVO) {

        if (searchVO == null) {
            throw new IllegalArgumentException("검색 조건이 없습니다.");
        }

        // 행사 ID는 화면 값이 아니라 설정값(landing.event-id) 사용
        searchVO.setEventId(landingProperties.requireEventId());

        int page = searchVO.getPage() == null ? 1 : searchVO.getPage();
        int pageSize = searchVO.getPageSize() == null ? 15 : searchVO.getPageSize();

        if (page < 1) {
            searchVO.setPage(1);
        }

        if (pageSize < 1 || pageSize > 500) {
            searchVO.setPageSize(15);
        }
    }

//    private boolean isBlank(String value) {
//        return value == null || value.trim().isEmpty();
//    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}