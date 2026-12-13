package com.subowen.common.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 员工实体，对应数据库 employee 表。
 * empno 为业务主键，由录入方指定，不使用自增主键。
 */
@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @Column(name = "empno", length = 20, nullable = false)
    private String empno;

    @Column(name = "ename", length = 20)
    private String ename;

    @Column(name = "job", length = 20)
    private String job;

    @Column(name = "deptname", length = 20)
    private String deptname;

    @Column(name = "address", length = 60)
    private String address;

    @Column(name = "sal")
    private Double sal;

    @Column(name = "hiredate", length = 20)
    private String hiredate;

    public Employee() {
    }

    public Employee(String empno, String ename, String job, String deptname,
                    String address, Double sal, String hiredate) {
        this.empno = empno;
        this.ename = ename;
        this.job = job;
        this.deptname = deptname;
        this.address = address;
        this.sal = sal;
        this.hiredate = hiredate;
    }

    public String getEmpno() {
        return empno;
    }

    public void setEmpno(String empno) {
        this.empno = empno;
    }

    public String getEname() {
        return ename;
    }

    public void setEname(String ename) {
        this.ename = ename;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getDeptname() {
        return deptname;
    }

    public void setDeptname(String deptname) {
        this.deptname = deptname;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getSal() {
        return sal;
    }

    public void setSal(Double sal) {
        this.sal = sal;
    }

    public String getHiredate() {
        return hiredate;
    }

    public void setHiredate(String hiredate) {
        this.hiredate = hiredate;
    }

    @Override
    public String toString() {
        return "Employee{empno='" + empno + "', ename='" + ename + "', job='" + job
                + "', deptname='" + deptname + "', address='" + address
                + "', sal=" + sal + ", hiredate='" + hiredate + "'}";
    }
}
