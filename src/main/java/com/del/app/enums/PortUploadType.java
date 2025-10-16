package com.del.app.enums;

public enum PortUploadType {
    New(1),
    Existing(2),
    Additional(3),
    Lender_Loan_Documents(4);

    private int value;

    PortUploadType(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }
}
