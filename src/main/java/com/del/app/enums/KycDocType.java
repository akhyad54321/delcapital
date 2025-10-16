package com.del.app.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum KycDocType {
    AADHAAR_CARD,
    PAN_CARD,
    DRIVING_LICENSE,
    PASSPORT,
    VOTER_ID,
    OTHER_DOCUMENT;

    public static List<String> getAllKycNames() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

}
