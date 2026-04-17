package com.procurement.request.entity;

import java.util.Arrays;

public enum SpecOperator {
    GTE(">="),
    LTE("<="),
    EQ("=");

    private final String dbValue;

    SpecOperator(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static SpecOperator fromDbValue(String dbValue) {
        return Arrays.stream(values())
                .filter(operator -> operator.dbValue.equals(dbValue))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown operator value: " + dbValue));
    }
}
