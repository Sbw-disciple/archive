package com.subowen.provider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 员工服务提供者，对外暴露 /emp/** 接口，并向 Eureka 注册自己。
 * 实体类位于 emp-common 模块的 com.subowen.common.entity 包下，
 * 与启动类不同包，必须用 @EntityScan 显式指定扫描路径，否则 JPA 报 Not a managed type。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EntityScan(basePackages = "com.subowen.common.entity")
public class ProviderApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProviderApplication.class, args);
        System.out.println("员工管理系统-服务提供者已启动: http://localhost:8001/emp/all");
    }
}
