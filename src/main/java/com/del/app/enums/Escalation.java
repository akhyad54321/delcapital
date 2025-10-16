package com.del.app.enums;

public enum Escalation {

    Zero("00"),
    One("01"),
    Two("02");
    private String value;

    Escalation(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
