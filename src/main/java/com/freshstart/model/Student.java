package com.freshstart.model;

import com.freshstart.model.enums.RoleType;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
@PrimaryKeyJoinColumn(name = "user_id")
public class Student extends User {

    @Column(name = "matric_number", nullable = false, unique = true, length = 50)
    private String matricNumber;

    @Column(name = "department", nullable = false, length = 120)
    private String department;

    @Column(name = "level", nullable = false)
    private Integer level = 100;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Checklist> checklists = new ArrayList<>();

    public Student() {
        setRoleType(RoleType.STUDENT);
    }

    public String getMatricNumber() { return matricNumber; }
    public void setMatricNumber(String matricNumber) { this.matricNumber = matricNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }

    public List<Checklist> getChecklists() { return checklists; }
    public void setChecklists(List<Checklist> checklists) { this.checklists = checklists; }
}
