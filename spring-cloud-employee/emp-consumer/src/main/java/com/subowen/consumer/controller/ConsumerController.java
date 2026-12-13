package com.subowen.consumer.controller;

import com.subowen.common.entity.Employee;
import com.subowen.consumer.client.EmployeeClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 消费者接口，方法体内部通过 Feign 远程调用 emp-provider。
 * 这一层用来验证 Feign 调用与 Hystrix 熔断。
 */
@RestController
@RequestMapping("/consumer/emp")
public class ConsumerController {

    @Autowired
    private EmployeeClient employeeClient;

    @GetMapping("/all")
    public List<Employee> findAll() {
        return employeeClient.findAll();
    }

    @GetMapping("/{empno}")
    public Employee findById(@PathVariable("empno") String empno) {
        return employeeClient.findById(empno);
    }

    @PostMapping
    public Employee add(@RequestBody Employee employee) {
        return employeeClient.add(employee);
    }

    @PutMapping
    public Employee update(@RequestBody Employee employee) {
        return employeeClient.update(employee);
    }

    @DeleteMapping("/{empno}")
    public Map<String, Object> delete(@PathVariable("empno") String empno) {
        return employeeClient.delete(empno);
    }
}
