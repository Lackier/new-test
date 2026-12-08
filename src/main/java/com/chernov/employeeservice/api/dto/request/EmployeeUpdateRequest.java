package com.chernov.employeeservice.api.dto.request;

import com.chernov.employeeservice.domain.entity.Sex;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.openapitools.jackson.nullable.JsonNullable;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Past;
import javax.validation.constraints.Size;
import java.time.LocalDate;

import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.*;
import static com.chernov.employeeservice.domain.constants.EmployeeValidationMessages.*;
import static com.chernov.employeeservice.domain.constants.PaginationDefaults.*;

/**
 * Every field is optional: only non-null fields are applied to the stored employee,
 * allowing full or partial updates through PUT /employees/{id}. middleName and
 * maternalLastName use JsonNullable so an explicit {@code null} (clear the field) can be
 * told apart from the key simply being absent (leave the field untouched).
 *
 * Deliberately NOT a record (unlike EmployeeRequest/EmployeeResponse/ApiError): verified with
 * a standalone javac reproduction that Lombok 1.18.30's @Builder.Default on a record component
 * compiles with only a warning ("requires an initializing expression") and silently produces no
 * default at all - the component ends up null, not JsonNullable.undefined(). That breaks the
 * exact semantics this class exists for, so middleName/maternalLastName need a real field
 * initializer, which only a class supports here.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload used to update an employee; any subset of fields may be sent")
public class EmployeeUpdateRequest {

    @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
    private String firstName;

    @Builder.Default
    @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
    @Schema(type = "string", description = "Omit to leave unchanged, send null to clear it")
    private JsonNullable<String> middleName = JsonNullable.undefined();

    @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
    private String paternalLastName;

    @Builder.Default
    @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
    @Schema(type = "string", description = "Omit to leave unchanged, send null to clear it")
    private JsonNullable<String> maternalLastName = JsonNullable.undefined();

    @Min(value = MIN_AGE, message = AGE_RANGE)
    @Max(value = MAX_AGE, message = AGE_RANGE)
    private Integer age;

    private Sex sex;

    @Past(message = BIRTH_DATE_PAST)
    @JsonFormat(pattern = BIRTH_DATE_PATTERN)
    @Schema(pattern = BIRTH_DATE_PATTERN, type = "string")
    private LocalDate birthDate;

    @Size(max = MAX_TEXT_LENGTH, message = TEXT_TOO_LONG)
    private String position;

    private Boolean active;
}
