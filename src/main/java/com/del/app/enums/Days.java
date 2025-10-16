package com.del.app.enums;

public enum Days {


    MONDAY(1),
    TUESDAY(2),
    WEDNESDAY(3),
    THURSDAY(4),
    FRIDAY(5),
    SATURDAY(6),
    SUNDAY(7);

    private int value;

    Days(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

}
