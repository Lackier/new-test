package com.chernov.employeeservice.api.dto.request;

import com.chernov.employeeservice.domain.entity.Sex;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import javax.validation.constraints.*;
import java.time.LocalDate;

import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.*;
import static com.chernov.employeeservice.domain.constants.EmployeeValidationMessages.*;

@Builder
@Schema(description = "Payload used to create a new employee")
public record EmployeeRequest(

        @NotBlank(message = FIRST_NAME_REQUIRED)
        @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
        @Schema(example = "Maria")
        String firstName,

        @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
        @Schema(example = "Guadalupe")
        String middleName,

        @NotBlank(message = PATERNAL_LAST_NAME_REQUIRED)
        @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
        @Schema(example = "Gonzalez")
        String paternalLastName,

        @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
        @Schema(example = "Perez")
        String maternalLastName,

        @NotNull(message = AGE_REQUIRED)
        @Min(value = MIN_AGE, message = AGE_RANGE)
        @Max(value = MAX_AGE, message = AGE_RANGE)
        @Schema(example = "32")
        Integer age,

        @Schema(description = "Defaults to UNSPECIFIED when not provided", example = "FEMALE")
        Sex sex,

        @NotNull(message = BIRTH_DATE_REQUIRED)
        @Past(message = BIRTH_DATE_PAST)
        @JsonFormat(pattern = BIRTH_DATE_PATTERN)
        @Schema(example = "15-04-1992", pattern = BIRTH_DATE_PATTERN, type = "string")
        LocalDate birthDate,

        @NotBlank(message = POSITION_REQUIRED)
        @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
        @Schema(example = "Software Engineer")
        String position,

        @Schema(description = "Defaults to true when not provided", example = "true")
        Boolean active) {
}
