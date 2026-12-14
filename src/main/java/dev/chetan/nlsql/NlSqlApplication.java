package dev.chetan.nlsql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class NlSqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(NlSqlApplication.class, args);
    }
}
