package com.del.app.service.serviceImpl.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import static com.del.app.constants.ExcelMsgConstants.*;

@Component
public class ExcelFileServiceUtils {
    private static final Logger logger = LogManager.getLogger(DashboardServiceUtils.class);
    protected String[] PORTFOLIO_HEADERS = {
            ID,
            CREATED_BY,
            CREATION_DATE,
            LAST_MODIFIED_BY,
            LAST_MODIFIED_DATE,
            FILE_NAME,
            TEMPLATE_NAME
    };
    protected CellStyle yellowCellStyle(Workbook workbook) {
        CellStyle yellowCellStyle = workbook.createCellStyle();
        yellowCellStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        yellowCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font yellowBoldFont = workbook.createFont();
        yellowBoldFont.setBold(true);
        yellowCellStyle.setFont(yellowBoldFont);
        return yellowCellStyle;
    }
}
