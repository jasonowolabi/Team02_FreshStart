package com.freshstart.model;

import com.freshstart.model.enums.RoleType;
import jakarta.persistence.*;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "user_id")
public class Admin extends User {

    @Column(name = "staff_code", unique = true, length = 50)
    private String staffCode;

    @Column(name = "admin_role", nullable = false, length = 80)
    private String adminRole;

    public Admin() {
        setRoleType(RoleType.ADMIN);
    }

    public String getStaffCode() { return staffCode; }
    public void setStaffCode(String staffCode) { this.staffCode = staffCode; }

    public String getAdminRole() { return adminRole; }
    public void setAdminRole(String adminRole) { this.adminRole = adminRole; }
}
