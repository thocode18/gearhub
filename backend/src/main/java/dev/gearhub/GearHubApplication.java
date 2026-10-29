package dev.gearhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GearHubApplication {
  public static void main(String[] args) {
    SpringApplication.run(GearHubApplication.class, args);
  }
}
