package com.chernov.employeeservice.mapper;

import com.chernov.employeeservice.api.dto.request.EmployeeRequest;
import com.chernov.employeeservice.api.dto.request.EmployeeUpdateRequest;
import com.chernov.employeeservice.api.dto.response.EmployeeResponse;
import com.chernov.employeeservice.domain.entity.Employee;
import com.chernov.employeeservice.domain.entity.Sex;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest request) {
        return new Employee(
                request.getFirstName(),
                request.getMiddleName(),
                request.getPaternalLastName(),
                request.getMaternalLastName(),
                request.getAge(),
                request.getSex() == null ? Sex.UNSPECIFIED : request.getSex(),
                request.getBirthDate(),
                request.getPosition(),
                request.getActive() == null || request.getActive());
    }

    public void applyUpdate(Employee employee, EmployeeUpdateRequest update) {
        if (update.getFirstName() != null) {
            employee.changeFirstName(update.getFirstName());
        }
        if (update.getMiddleName().isPresent()) {
            employee.changeMiddleName(update.getMiddleName().get());
        }
        if (update.getPaternalLastName() != null) {
            employee.changePaternalLastName(update.getPaternalLastName());
        }
        if (update.getMaternalLastName().isPresent()) {
            employee.changeMaternalLastName(update.getMaternalLastName().get());
        }
        if (update.getAge() != null) {
            employee.changeAge(update.getAge());
        }
        if (update.getSex() != null) {
            employee.changeSex(update.getSex());
        }
        if (update.getBirthDate() != null) {
            employee.changeBirthDate(update.getBirthDate());
        }
        if (update.getPosition() != null) {
            employee.changePosition(update.getPosition());
        }
        if (update.getActive() != null) {
            employee.changeActive(update.getActive());
        }
    }

    public EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .middleName(employee.getMiddleName())
                .paternalLastName(employee.getPaternalLastName())
                .maternalLastName(employee.getMaternalLastName())
                .age(employee.getAge())
                .sex(employee.getSex())
                .birthDate(employee.getBirthDate())
                .position(employee.getPosition())
                .registrationDate(employee.getRegistrationDate())
                .active(employee.isActive())
                .build();
    }

    public List<EmployeeResponse> toResponseList(List<Employee> employees) {
        return employees.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Page<EmployeeResponse> toResponsePage(Page<Employee> employees) {
        return employees.map(this::toResponse);
    }
}
