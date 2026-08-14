package ro.employeeleavehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dept_id")
    private Integer deptId;

    @Column(name = "department_name", nullable = false)
    private String departmentName;

    @Column(name = "max_absent_employees", nullable = false)
    private Integer maxAbsentEmployees;

    @Column(name = "manager_id")
    private Integer managerId;

    public Department() {
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Integer getMaxAbsentEmployees() {
        return maxAbsentEmployees;
    }

    public void setMaxAbsentEmployees(Integer maxAbsentEmployees) {
        this.maxAbsentEmployees = maxAbsentEmployees;
    }

    public Integer getManagerId() {
        return managerId;
    }

    public void setManagerId(Integer managerId) {
        this.managerId = managerId;
    }
}