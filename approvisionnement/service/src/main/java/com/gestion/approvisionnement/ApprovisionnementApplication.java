package com.gestion.approvisionnement;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.gestion.approvisionnement.infrastructure.persistence.mapper")
@EnableKafka
@EnableScheduling
public class ApprovisionnementApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApprovisionnementApplication.class, args);
    }
}
