package com.subowen.consumer.client;

import com.subowen.common.entity.Employee;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * Feign 客户端：声明式调用 emp-provider 的接口。
 * 当 emp-provider 不可用或调用超时时，自动进入 EmployeeClientFallback 熔断降级。
 */
@FeignClient(name = "emp-provider", fallback = EmployeeClientFallback.class)
public interface EmployeeClient {

    @GetMapping("/emp/all")
    List<Employee> findAll();

    @GetMapping("/emp/{empno}")
    Employee findById(@PathVariable("empno") String empno);

    @PostMapping("/emp")
    Employee add(@RequestBody Employee employee);

    @PutMapping("/emp")
    Employee update(@RequestBody Employee employee);

    @DeleteMapping("/emp/{empno}")
    Map<String, Object> delete(@PathVariable("empno") String empno);
}
