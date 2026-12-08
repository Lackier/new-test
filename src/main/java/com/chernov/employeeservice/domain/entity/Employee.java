package com.chernov.employeeservice.domain.entity;

import com.chernov.employeeservice.domain.exception.InvalidEmployeeDataException;
import com.chernov.employeeservice.domain.util.AgeBirthDateConsistency;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.chernov.employeeservice.domain.constants.EmployeeValidationMessages.AGE_BIRTH_DATE_MISMATCH;

/**
 * No public setters/@Builder on purpose: every mutation goes through a named change*
 * method so the class reads like a domain model, not a bag of fields. The age/birthDate
 * invariant is still re-checked by EmployeeServiceImpl before save (for a clean 400), but
 * the @PrePersist/@PreUpdate guard here is the last line of defense if that check is ever
 * bypassed or a new write path is added later.
 */
@Entity
@Table(name = "employees")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    private String middleName;

    @Column(nullable = false)
    private String paternalLastName;

    private String maternalLastName;

    @Column(nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sex sex;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(name = "job_position", nullable = false)
    private String position;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime registrationDate;

    @Column(nullable = false)
    private boolean active;

    @Version
    @Column(nullable = false)
    private Long version;

    // @ConstructorProperties lets MapStruct match constructor params to source properties by
    // name without relying on the -parameters compiler flag being set.
    @java.beans.ConstructorProperties({
            "firstName", "middleName", "paternalLastName", "maternalLastName",
            "age", "sex", "birthDate", "position", "active"
    })
    public Employee(String firstName, String middleName, String paternalLastName, String maternalLastName,
                     Integer age, Sex sex, LocalDate birthDate, String position, boolean active) {
        this.firstName = firstName;
        this.middleName = middleName;
        this.paternalLastName = paternalLastName;
        this.maternalLastName = maternalLastName;
        this.age = age;
        this.sex = sex;
        this.birthDate = birthDate;
        this.position = position;
        this.active = active;
    }

    public void changeFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void changeMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public void changePaternalLastName(String paternalLastName) {
        this.paternalLastName = paternalLastName;
    }

    public void changeMaternalLastName(String maternalLastName) {
        this.maternalLastName = maternalLastName;
    }

    public void changeAge(Integer age) {
        this.age = age;
    }

    public void changeSex(Sex sex) {
        this.sex = sex;
    }

    public void changeBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public void changePosition(String position) {
        this.position = position;
    }

    public void changeActive(boolean active) {
        this.active = active;
    }

    @PrePersist
    @PreUpdate
    private void checkInvariants() {
        if (AgeBirthDateConsistency.isNotConsistent(age, birthDate)) {
            throw new InvalidEmployeeDataException(AGE_BIRTH_DATE_MISMATCH);
        }
    }
}
