package com.chernov.employeeservice.api.dto.response;

import com.chernov.employeeservice.domain.entity.Sex;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.BIRTH_DATE_PATTERN;

@Builder
@Schema(description = "Employee as returned by the API")
public record EmployeeResponse(

        Long id,
        String firstName,
        String middleName,
        String paternalLastName,
        String maternalLastName,
        Integer age,
        Sex sex,

        @JsonFormat(pattern = BIRTH_DATE_PATTERN)
        @Schema(pattern = BIRTH_DATE_PATTERN, type = "string")
        LocalDate birthDate,

        String position,

        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime registrationDate,

        boolean active) {
}
