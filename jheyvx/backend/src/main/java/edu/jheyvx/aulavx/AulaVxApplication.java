package edu.jheyvx.aulavx;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
@SpringBootApplication @EnableJpaRepositories(considerNestedRepositories=true) public class AulaVxApplication { public static void main(String[] args){SpringApplication.run(AulaVxApplication.class,args);} }
