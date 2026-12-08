package com.chernov.employeeservice.api.controller;

import com.chernov.employeeservice.api.dto.exception.ApiError;
import com.chernov.employeeservice.api.dto.request.EmployeeRequest;
import com.chernov.employeeservice.api.dto.request.EmployeeSortField;
import com.chernov.employeeservice.api.dto.request.EmployeeUpdateRequest;
import com.chernov.employeeservice.api.dto.response.EmployeeResponse;
import com.chernov.employeeservice.api.dto.response.PageResponse;
import com.chernov.employeeservice.domain.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

import static com.chernov.employeeservice.domain.constants.EmployeeFieldLimits.*;
import static com.chernov.employeeservice.domain.constants.EmployeeValidationMessages.*;
import static com.chernov.employeeservice.domain.constants.PaginationDefaults.*;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/v1/employees")
@Validated
@Tag(name = "Employees", description = "Operations for managing employees")
public class EmployeeController {

    private static final String NOT_FOUND_DESCRIPTION = "Employee not found";
    private static final String BAD_REQUEST_DESCRIPTION = "Validation error";

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @Operation(summary = "List all employees (paginated)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employees listed successfully"),
            @ApiResponse(responseCode = "400", description = BAD_REQUEST_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<PageResponse<EmployeeResponse>> getAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE)
            @Min(MIN_PAGE_SIZE) @Max(MAX_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "ID") EmployeeSortField sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction) {
        Sort sort = Sort.by(direction, sortBy.getProperty());
        return ResponseEntity.ok(PageResponse.from(employeeService.findAll(PageRequest.of(page, size, sort))));
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees by partial name match (paginated)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Search executed successfully"),
            @ApiResponse(responseCode = "400", description = BAD_REQUEST_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<PageResponse<EmployeeResponse>> search(
            @RequestParam @Parameter(description = "Partial name to search for") String name,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE)
            @Min(MIN_PAGE_SIZE) @Max(MAX_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "ID") EmployeeSortField sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction) {
        Sort sort = Sort.by(direction, sortBy.getProperty());
        return ResponseEntity.ok(PageResponse.from(employeeService.search(name, PageRequest.of(page, size, sort))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an employee by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found"),
            @ApiResponse(responseCode = "404", description = NOT_FOUND_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EmployeeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create one or more employees")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employees created successfully"),
            @ApiResponse(responseCode = "400", description = BAD_REQUEST_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<List<EmployeeResponse>> create(@Valid @RequestBody List<@Valid EmployeeRequest> requests) {
        List<EmployeeResponse> created = employeeService.create(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update all or some fields of an employee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated successfully"),
            @ApiResponse(responseCode = "400", description = BAD_REQUEST_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = NOT_FOUND_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EmployeeResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody EmployeeUpdateRequest request) {
        return ResponseEntity.ok(employeeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee deleted successfully", content = @Content()),
            @ApiResponse(responseCode = "404", description = NOT_FOUND_DESCRIPTION,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
