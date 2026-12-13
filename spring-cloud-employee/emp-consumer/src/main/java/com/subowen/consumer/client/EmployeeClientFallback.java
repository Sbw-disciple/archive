package com.subowen.consumer.client;

import com.subowen.common.entity.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hystrix 熔断降级实现：provider 宕机或超时后，返回降级数据而不是抛出异常。
 */
@Component
public class EmployeeClientFallback implements EmployeeClient {

    private static final Logger log = LoggerFactory.getLogger(EmployeeClientFallback.class);

    @Override
    public List<Employee> findAll() {
        log.warn("Feign 调用 findAll 失败，已触发熔断降级");
        return Collections.emptyList();
    }

    @Override
    public Employee findById(String empno) {
        log.warn("Feign 调用 findById 失败，已触发熔断降级：empno={}", empno);
        Employee employee = new Employee();
        employee.setEmpno(empno);
        employee.setEname("服务不可用");
        employee.setJob("已熔断降级");
        employee.setDeptname("-");
        employee.setAddress("-");
        employee.setSal(0D);
        employee.setHiredate("-");
        return employee;
    }

    @Override
    public Employee add(Employee employee) {
        log.warn("Feign 调用 add 失败，已触发熔断降级");
        return fallbackEmployee(employee.getEmpno(), "新增失败-已熔断");
    }

    @Override
    public Employee update(Employee employee) {
        log.warn("Feign 调用 update 失败，已触发熔断降级");
        return fallbackEmployee(employee.getEmpno(), "修改失败-已熔断");
    }

    @Override
    public Map<String, Object> delete(String empno) {
        log.warn("Feign 调用 delete 失败，已触发熔断降级：empno={}", empno);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("empno", empno);
        result.put("success", false);
        result.put("message", "删除失败-已熔断降级");
        return result;
    }

    private Employee fallbackEmployee(String empno, String job) {
        Employee employee = new Employee();
        employee.setEmpno(empno);
        employee.setEname("服务不可用");
        employee.setJob(job);
        employee.setDeptname("-");
        employee.setAddress("-");
        employee.setSal(0D);
        employee.setHiredate("-");
        return employee;
    }
}
