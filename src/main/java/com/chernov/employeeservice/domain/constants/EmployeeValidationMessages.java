package com.chernov.employeeservice.domain.constants;

import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.MAX_AGE;
import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.MAX_TEXT_LENGTH;
import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.MIN_AGE;

public final class EmployeeValidationMessages {

    private EmployeeValidationMessages() {
    }

    public static final String FIRST_NAME_REQUIRED = "firstName is required";
    public static final String PATERNAL_LAST_NAME_REQUIRED = "paternalLastName is required";
    public static final String AGE_REQUIRED = "age is required";
    public static final String AGE_RANGE = "age must be between " + MIN_AGE + " and " + MAX_AGE;
    public static final String BIRTH_DATE_REQUIRED = "birthDate is required";
    public static final String BIRTH_DATE_PAST = "birthDate must be in the past";
    public static final String POSITION_REQUIRED = "position is required";
    public static final String EMPLOYEE_LIST_NOT_EMPTY = "at least one employee must be provided";
    public static final String SEARCH_NAME_REQUIRED = "name query parameter is required";
    public static final String AGE_BIRTH_DATE_MISMATCH = "age does not match the number of full years since birthDate";
    public static final String TEXT_TOO_LONG = "must be at most " + MAX_TEXT_LENGTH + " characters";
}
