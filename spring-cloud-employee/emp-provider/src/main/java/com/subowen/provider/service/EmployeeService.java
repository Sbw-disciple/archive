package com.subowen.provider.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.subowen.common.entity.Employee;
import com.subowen.provider.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 员工业务层，读写数据库的同时维护 Redis 缓存。
 * 查询：先读取缓存，命中直接返回；未命中查询数据库并回写缓存。
 * 增删改：先删除缓存，再操作数据库，保证下次查询能取到最新数据。
 */
@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);
    private static final String KEY_ALL = "emp:all";
    private static final String KEY_PREFIX = "emp:";
    private static final long EXPIRE_SECONDS = 60L;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 查询全部员工 */
    public List<Employee> findAll() {
        String json = redisTemplate.opsForValue().get(KEY_ALL);
        if (json != null) {
            log.info("查询全部员工：命中 Redis 缓存");
            return readList(json);
        }
        log.info("查询全部员工：缓存未命中，查询 MySQL 并回写缓存");
        List<Employee> list = employeeRepository.findAll();
        redisTemplate.opsForValue().set(KEY_ALL, write(list), EXPIRE_SECONDS, TimeUnit.SECONDS);
        return list;
    }

    /** 按员工编号查询单个员工 */
    public Employee findById(String empno) {
        String json = redisTemplate.opsForValue().get(KEY_PREFIX + empno);
        if (json != null) {
            log.info("查询员工 {}：命中 Redis 缓存", empno);
            return readObject(json);
        }
        log.info("查询员工 {}：缓存未命中，查询 MySQL 并回写缓存", empno);
        Employee employee = employeeRepository.findById(empno).orElse(null);
        if (employee != null) {
            redisTemplate.opsForValue()
                    .set(KEY_PREFIX + empno, write(employee), EXPIRE_SECONDS, TimeUnit.SECONDS);
        }
        return employee;
    }

    /** 新增员工：先清缓存，再写库 */
    public Employee add(Employee employee) {
        evictCache(employee.getEmpno());
        return employeeRepository.save(employee);
    }

    /** 修改员工：先清缓存，再写库 */
    public Employee update(Employee employee) {
        evictCache(employee.getEmpno());
        return employeeRepository.save(employee);
    }

    /** 删除员工：先清缓存，再删库 */
    public void delete(String empno) {
        evictCache(empno);
        employeeRepository.deleteById(empno);
    }

    /** 删除单条缓存与列表缓存，必须在数据库写操作之前调用 */
    private void evictCache(String empno) {
        redisTemplate.delete(KEY_PREFIX + empno);
        redisTemplate.delete(KEY_ALL);
        log.info("已清除缓存：emp:{} 与 emp:all", empno);
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("缓存序列化失败", e);
        }
    }

    private Employee readObject(String json) {
        try {
            return objectMapper.readValue(json, Employee.class);
        } catch (Exception e) {
            return null;
        }
    }

    private List<Employee> readList(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<Employee>>() {
            });
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
