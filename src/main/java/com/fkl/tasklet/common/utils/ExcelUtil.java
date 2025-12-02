package com.fkl.tasklet.common.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.builder.ExcelWriterSheetBuilder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

public class ExcelUtil {

    /**
     * 将数据写入 Excel，并返回 InputStream
     *
     * @param data      要导出的数据列表
     * @param clazz     数据对应的 DTO 类（带 @ExcelProperty）
     * @param sheetName 工作表名称（可选）
     * @return InputStream 流（调用方需负责关闭）
     */
    public static <T> InputStream generateExcelInputStream(List<T> data, Class<T> clazz, String sheetName) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ExcelWriterSheetBuilder sheetBuilder = EasyExcel.write(outputStream, clazz)
                .autoCloseStream(true)
                .sheet(sheetName != null ? sheetName : "Sheet1");

        // 执行写入
        sheetBuilder.doWrite(data);

        // 转为 InputStream
        return new ByteArrayInputStream(outputStream.toByteArray());
    }

    public static <T> InputStream generateExcelInputStream(List<T> data, Class<T> clazz) {
        return generateExcelInputStream(data, clazz, "Sheet1");
    }
}