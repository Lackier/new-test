package com.chernov.employeeservice.api.dto.request;

/**
 * Allow-list of fields {@code GET /v1/employees} and {@code /search} can sort by, mapped to the
 * actual entity property name. Keeps arbitrary/unsafe property names out of {@code Sort}.
 */
public enum EmployeeSortField {
    ID("id"),
    FIRST_NAME("firstName"),
    PATERNAL_LAST_NAME("paternalLastName"),
    AGE("age"),
    BIRTH_DATE("birthDate"),
    REGISTRATION_DATE("registrationDate");

    private final String property;

    EmployeeSortField(String property) {
        this.property = property;
    }

    public String getProperty() {
        return property;
    }
}
