package com.del.app.enums;

public enum FamilyHouseHoldingIncome {
    LESS_THAN_3_LACS("Micro Finance Loan"),
    GREATER_THAN_3_LACS("Personal Loan");

    private String name;
    FamilyHouseHoldingIncome(String name) {
        this.name = name;
    }

    public String getName(){
        return name;
    }
}
