package com.subowen.provider.controller;

import com.subowen.common.entity.Employee;
import com.subowen.provider.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 员工服务对外接口，供 Feign 与 Zuul 调用。
 */
@RestController
@RequestMapping("/emp")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/all")
    public List<Employee> findAll() {
        return employeeService.findAll();
    }

    @GetMapping("/{empno}")
    public Employee findById(@PathVariable("empno") String empno) {
        return employeeService.findById(empno);
    }

    @PostMapping
    public Employee add(@RequestBody Employee employee) {
        return employeeService.add(employee);
    }

    @PutMapping
    public Employee update(@RequestBody Employee employee) {
        return employeeService.update(employee);
    }

    @DeleteMapping("/{empno}")
    public Map<String, Object> delete(@PathVariable("empno") String empno) {
        employeeService.delete(empno);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("empno", empno);
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }
}
