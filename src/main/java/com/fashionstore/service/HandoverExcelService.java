package com.fashionstore.service;

import com.fashionstore.service.HandoverService.HandoverBatch;
import com.fashionstore.service.HandoverService.HandoverOrder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class HandoverExcelService {
    private static final String[] HEADERS = { "STT", "Mã đơn hàng", "Thời điểm bàn giao", "Người nhận",
            "Số điện thoại", "Địa chỉ", "Sản phẩm / SKU / số lượng", "Thanh toán", "Tổng tiền" };
    private static final int[] COLUMN_WIDTHS = { 7, 20, 23, 26, 17, 42, 62, 23, 18 };

    public byte[] create(LocalDate date, List<HandoverBatch> batches) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (batches.isEmpty()) {
                Sheet sheet = workbook.createSheet("Ban giao");
                sheet.createRow(0).createCell(0).setCellValue("Không có đơn bàn giao ngày " + date);
                sheet.setColumnWidth(0, 80 * 256);
            } else {
                for (HandoverBatch batch : batches) {
                    createBatchSheet(workbook, date, batch);
                }
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Không thể tạo file Excel bàn giao", e);
        }
    }

    private void createBatchSheet(Workbook workbook, LocalDate date, HandoverBatch batch) {
        Sheet sheet = workbook.createSheet(batch.getBatchCode());
        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        var titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 15);
        titleStyle.setFont(titleFont);

        Row title = sheet.createRow(0);
        title.setHeightInPoints(26);
        Cell titleCell = title.createCell(0);
        titleCell.setCellValue("BIÊN BẢN BÀN GIAO ĐƠN HÀNG");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, HEADERS.length - 1));

        Row metadata = sheet.createRow(1);
        metadata.createCell(0).setCellValue("Mã đợt: " + batch.getBatchCode());
        metadata.createCell(3).setCellValue("Ngày: " + date);
        metadata.createCell(6).setCellValue("Số đơn: " + batch.getOrders().size());
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 2));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 3, 5));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 6, 8));

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        var headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        Row header = sheet.createRow(3);
        for (int column = 0; column < HEADERS.length; column++) {
            Cell cell = header.createCell(column);
            cell.setCellValue(HEADERS[column]);
            cell.setCellStyle(headerStyle);
        }

        int rowNumber = 4;
        int sequence = 1;
        for (HandoverOrder order : batch.getOrders()) {
            Row row = sheet.createRow(rowNumber++);
            row.createCell(0).setCellValue(sequence++);
            row.createCell(1).setCellValue(order.getOrderCode());
            row.createCell(2).setCellValue(order.getHandedOverAtText());
            row.createCell(3).setCellValue(order.getReceiverName());
            row.createCell(4).setCellValue(order.getPhone());
            row.createCell(5).setCellValue(order.getAddress());
            row.createCell(6).setCellValue(order.getItems());
            row.createCell(7).setCellValue(order.getPaymentMethod());
            Cell amount = row.createCell(8);
            amount.setCellValue(order.getAmount() == null ? 0d : order.getAmount().doubleValue());
            CellStyle amountStyle = workbook.createCellStyle();
            amountStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0 \"₫\""));
            amount.setCellStyle(amountStyle);
            row.setHeightInPoints(36);
        }

        int signatureRow = rowNumber + 2;
        Row giver = sheet.createRow(signatureRow);
        Row receiver = sheet.createRow(signatureRow + 1);
        giver.createCell(0).setCellValue("NGƯỜI BÀN GIAO");
        receiver.createCell(5).setCellValue("NGƯỜI NHẬN BÀN GIAO");
        sheet.addMergedRegion(new CellRangeAddress(signatureRow, signatureRow, 0, 3));
        sheet.addMergedRegion(new CellRangeAddress(signatureRow, signatureRow, 5, 8));
        sheet.addMergedRegion(new CellRangeAddress(signatureRow + 1, signatureRow + 1, 0, 3));
        sheet.addMergedRegion(new CellRangeAddress(signatureRow + 1, signatureRow + 1, 5, 8));
        receiver.createCell(0).setCellValue("(Ký, ghi rõ họ tên)");
        receiver.createCell(5).setCellValue("(Ký, ghi rõ họ tên)");
        receiver.setHeightInPoints(70);

        for (int column = 0; column < COLUMN_WIDTHS.length; column++) {
            sheet.setColumnWidth(column, COLUMN_WIDTHS[column] * 256);
        }
        sheet.createFreezePane(0, 4);
        sheet.setAutoFilter(new CellRangeAddress(3, Math.max(3, rowNumber - 1), 0, HEADERS.length - 1));
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setFitWidth((short) 1);
        sheet.getPrintSetup().setFitHeight((short) 0);
        sheet.setFitToPage(true);
        sheet.setRepeatingRows(CellRangeAddress.valueOf("4:4"));
        sheet.setMargin(Sheet.LeftMargin, 0.25);
        sheet.setMargin(Sheet.RightMargin, 0.25);
    }
}
