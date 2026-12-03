package com.java.spring_boot_practice.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "Department")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long departmentId;

    private String departmentCode;

    private String departmentName;

    // public Department() {
    // };

    // public Department(Long departmentId, String departmentCode, String
    // departmentName) {
    // this.departmentId = departmentId;
    // this.departmentCode = departmentCode;
    // this.departmentName = departmentName;
    // }

    // public Long getDepartmentId() {
    // return departmentId;
    // }

    // public void setDepartmentId(Long departmentId) {
    // this.departmentId = departmentId;
    // }

    // public String getDepartmentCode() {
    // return departmentCode;
    // }

    // public void setDepartmentCode(String departmentCode) {
    // this.departmentCode = departmentCode;
    // }

    // public String getDepartmentName() {
    // return departmentName;
    // }

    // public void setDepartmentName(String departmentName) {
    // this.departmentName = departmentName;
    // }

}
