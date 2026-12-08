package com.chernov.employeeservice.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable, hand-written replacement for serializing a raw Spring Data {@code Page}/{@code PageImpl}
 * directly: PageImpl's JSON shape (pageable, sort, numberOfElements, ...) is an implementation
 * detail, not a documented API contract, and Spring Data has warned about relying on it in some
 * versions. org.springframework.data.web.PagedModel (the built-in, non-HATEOAS wrapper for exactly
 * this) only exists from Spring Data 3.x / Spring Boot 3 onward, which this project doesn't target
 * (Spring Boot 2.7.18) - so this is a deliberately small equivalent for the four fields the API
 * actually needs to expose.
 */
@Getter
@Schema(description = "Paginated list of results")
public class PageResponse<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    private PageResponse(List<T> content, int page, int size, long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
