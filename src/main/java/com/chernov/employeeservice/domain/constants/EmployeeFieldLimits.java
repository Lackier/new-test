package com.chernov.employeeservice.domain.constants;

public final class EmployeeFieldLimits {

    private EmployeeFieldLimits() {
    }

    public static final String BIRTH_DATE_PATTERN = "dd-MM-yyyy";

    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 120;

    public static final int MAX_TEXT_LENGTH = 255;
}
