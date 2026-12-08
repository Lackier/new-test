package com.chernov.employeeservice.infrastructure.validation;

import org.openapitools.jackson.nullable.JsonNullable;

import javax.validation.valueextraction.ExtractedValue;
import javax.validation.valueextraction.UnwrapByDefault;
import javax.validation.valueextraction.ValueExtractor;

/**
 * Lets Bean Validation (e.g. @Size) "see inside" JsonNullable<T> fields: absent (undefined())
 * or an explicit null both extract as null, which every standard constraint treats as valid
 * (null-safety is @NotNull's job, not @Size's) — only a present non-null value is checked.
 * Auto-discovered by Hibernate Validator via META-INF/services/javax.validation.valueextraction.ValueExtractor.
 */
@UnwrapByDefault
public class JsonNullableValueExtractor implements ValueExtractor<JsonNullable<@ExtractedValue ?>> {

    @Override
    public void extractValues(JsonNullable<?> originalValue, ValueReceiver receiver) {
        receiver.value(null, originalValue.isPresent() ? originalValue.get() : null);
    }
}
