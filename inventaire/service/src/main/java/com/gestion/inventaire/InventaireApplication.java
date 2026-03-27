package com.gestion.inventaire;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.gestion.inventaire.infrastructure.persistence.mapper")
@EnableKafka
@EnableScheduling
public class InventaireApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventaireApplication.class, args);
    }
}
