package com.example.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication は @Configuration + @EnableAutoConfiguration + @ComponentScan をまとめたもの。
// WebClient.Builder / RestClient.Builder は Spring Boot の auto-configuration がBeanとして用意してくれる。
@SpringBootApplication
public class ClientApplication {

  public static void main(String[] args) {
    SpringApplication.run(ClientApplication.class, args);
  }
}
