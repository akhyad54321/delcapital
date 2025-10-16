package com.del.app.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum OwnershipIndicator {

    INDIVIDUAL("1"),
    AUTHORISED_USER("2"),
    GUARANTOR("3"),
    JOINT("4"),
    DECEASED("5");
    private String value;
    OwnershipIndicator(String value) {this.value = value;}

    public String value() {
        return value;
    }

    public static List<String> getAllNames() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    public static List<String> getAllValues() {
        return Arrays.stream(values())
                .map(OwnershipIndicator::value)
                .collect(Collectors.toList());
    }
}
