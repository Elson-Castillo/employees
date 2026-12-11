package com.one.mx.empleados.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Representa los datos persistidos de un empleado.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: entidad JPA.
 */
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String firstName;

    @Column(length = 80)
    private String secondName;

    @Column(nullable = false, length = 80)
    private String paternalLastName;

    @Column(length = 80)
    private String maternalLastName;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 30)
    private String sex;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 100)
    private String position;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean active;

    protected Employee() {
    }

    public Employee(EmployeeData data) {
        this.firstName = data.firstName;
        this.secondName = data.secondName;
        this.paternalLastName = data.paternalLastName;
        this.maternalLastName = data.maternalLastName;
        this.age = data.age;
        this.sex = data.sex;
        this.dateOfBirth = data.dateOfBirth;
        this.position = data.position;
        this.active = data.active;
    }

    public static final class EmployeeData {
        private String firstName;
        private String secondName;
        private String paternalLastName;
        private String maternalLastName;
        private Integer age;
        private String sex;
        private LocalDate dateOfBirth;
        private String position;
        private boolean active;

        public EmployeeData firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public EmployeeData secondName(String secondName) {
            this.secondName = secondName;
            return this;
        }

        public EmployeeData paternalLastName(String paternalLastName) {
            this.paternalLastName = paternalLastName;
            return this;
        }

        public EmployeeData maternalLastName(String maternalLastName) {
            this.maternalLastName = maternalLastName;
            return this;
        }

        public EmployeeData age(Integer age) {
            this.age = age;
            return this;
        }

        public EmployeeData sex(String sex) {
            this.sex = sex;
            return this;
        }

        public EmployeeData dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public EmployeeData position(String position) {
            this.position = position;
            return this;
        }

        public EmployeeData active(boolean active) {
            this.active = active;
            return this;
        }
    }

    /**
     * Asigna automáticamente la fecha y hora de alta antes de persistir el empleado.
     */
    @PrePersist
    void setCreationTimestamp() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }

    public String getPaternalLastName() {
        return paternalLastName;
    }

    public void setPaternalLastName(String paternalLastName) {
        this.paternalLastName = paternalLastName;
    }

    public String getMaternalLastName() {
        return maternalLastName;
    }

    public void setMaternalLastName(String maternalLastName) {
        this.maternalLastName = maternalLastName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
