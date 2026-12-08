package com.java.spring_boot_practice.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "Staff")
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long staffId;
    private String staffCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    private Long managerId;

    private String staffName;
    private Boolean isActive = true;

    // public Staff() {
    // };

    // public Staff(Long staffId, String staffCode, Department department, Long
    // managerId, String staffName) {
    // this.staffId = staffId;
    // this.staffCode = staffCode;
    // this.department = department;
    // this.managerId = managerId;
    // this.staffName = staffName;
    // }

    // public Long getStaffId() {
    // return staffId;
    // }

    // public void setStaffId(Long staffId) {
    // this.staffId = staffId;
    // }

    // public String getStaffCode() {
    // return staffCode;
    // }

    // public void setStaffCode(String staffCode) {
    // this.staffCode = staffCode;
    // }

    // public Department getDepartment() {
    // return department;
    // }

    // public void setDepartment(Department department) {
    // this.department = department;
    // }

    // public Long getManagerId() {
    // return managerId;
    // }

    // public void setManagerId(Long managerId) {
    // this.managerId = managerId;
    // }

    // public String getStaffName() {
    // return staffName;
    // }

    // public void setStaffName(String staffName) {
    // this.staffName = staffName;
    // };

}
