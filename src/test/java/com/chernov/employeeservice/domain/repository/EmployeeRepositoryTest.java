package com.chernov.employeeservice.domain.repository;

import com.chernov.employeeservice.domain.entity.Employee;
import com.chernov.employeeservice.domain.entity.Sex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        employeeRepository.saveAll(List.of(
                Employee.builder()
                        .firstName("Maria")
                        .middleName("Elena")
                        .paternalLastName("Gonzalez")
                        .maternalLastName("Lopez")
                        .age(30)
                        .sex(Sex.FEMALE)
                        .birthDate(LocalDate.of(1994, 1, 10))
                        .position("Developer")
                        .active(true)
                        .build(),
                Employee.builder()
                        .firstName("Juan")
                        .paternalLastName("Martinez")
                        .maternalLastName("Ramirez")
                        .age(40)
                        .sex(Sex.MALE)
                        .birthDate(LocalDate.of(1984, 3, 20))
                        .position("Manager")
                        .active(true)
                        .build()
        ));
    }

    @Test
    void searchByNamePart_matchesFirstName() {
        List<Employee> result = employeeRepository.searchByNamePart("mar", PageRequest.of(0, 20)).getContent();

        assertThat(result).extracting(Employee::getFirstName)
                .containsExactlyInAnyOrder("Maria", "Juan");
    }

    @Test
    void searchByNamePart_matchesPaternalLastName() {
        List<Employee> result = employeeRepository.searchByNamePart("gonzalez", PageRequest.of(0, 20)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("Maria");
    }

    @Test
    void searchByNamePart_noMatch_returnsEmpty() {
        List<Employee> result = employeeRepository.searchByNamePart("xyz", PageRequest.of(0, 20)).getContent();

        assertThat(result).isEmpty();
    }

    @Test
    void findAll_sortedByAgeDescending_ordersResults() {
        List<Employee> result = employeeRepository
                .findAll(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "age")))
                .getContent();

        assertThat(result).extracting(Employee::getAge).containsExactly(40, 30);
    }

    @Test
    void concurrentUpdate_withStaleVersion_throwsOptimisticLockingFailure() {
        Employee saved = employeeRepository.save(Employee.builder()
                .firstName("Carlos")
                .paternalLastName("Diaz")
                .age(28)
                .sex(Sex.MALE)
                .birthDate(LocalDate.of(1996, 6, 15))
                .position("QA")
                .active(true)
                .build());
        entityManager.flush();
        entityManager.clear();

        Employee copyA = employeeRepository.findById(saved.getId()).orElseThrow();
        entityManager.clear();
        Employee copyB = employeeRepository.findById(saved.getId()).orElseThrow();

        copyB.setPosition("Updated by B");
        employeeRepository.save(copyB);
        entityManager.flush();
        entityManager.clear();

        copyA.setPosition("Updated by A");
        assertThatThrownBy(() -> {
            employeeRepository.save(copyA);
            entityManager.flush();
        }).isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    void prePersist_setsRegistrationDate() {
        List<Employee> all = employeeRepository.findAll();

        assertThat(all).allMatch(e -> e.getRegistrationDate() != null);
    }
}
