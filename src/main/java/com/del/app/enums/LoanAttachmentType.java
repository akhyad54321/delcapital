package com.del.app.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum LoanAttachmentType {
    DIRECT_TRANSFER,
    EMAIL,
    LENDER_LOAN_DOCUMENT,
    COMMENTS,
    NOC,
    SETTLEMENT;
    public static List<String> getAllLoanNames() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }
}
