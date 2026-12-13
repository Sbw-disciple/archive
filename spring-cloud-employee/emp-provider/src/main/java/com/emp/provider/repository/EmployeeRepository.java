package com.emp.provider.repository;

import com.emp.common.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 员工数据访问层，主键类型为 String（empno）。
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {
}
