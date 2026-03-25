package com.shopsphere.forgot.password;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {
        "com.shopsphere.forgot.password.entity",
        "com.shopsphere.auth.entity"
})
public class ForgotPasswordServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ForgotPasswordServiceApplication.class, args);
    }
}