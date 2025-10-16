package com.del.app.enums;

public enum TemplateType {
    PORTFOLIO(301),
    PAYMENT_ACCOUNT_STATEMENT(302),
    PAYMENT_GATEWAY(303),
    PAYMENT_ORIGINAL_LENDER_SETTLEMENT(304),
    PAYMENT_DIRECT_TRANSFER(305),
    LENDER_LOAN_DOCUMENTS(306);

    private int value;

    TemplateType(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }
}
