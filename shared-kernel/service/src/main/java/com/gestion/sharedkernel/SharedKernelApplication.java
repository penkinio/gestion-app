package com.gestion.sharedkernel;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.gestion.sharedkernel.infrastructure.persistence.mapper")
public class SharedKernelApplication {
    public static void main(String[] args) {
        SpringApplication.run(SharedKernelApplication.class, args);
    }
}
