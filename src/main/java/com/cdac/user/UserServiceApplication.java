package com.cdac.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * user-service (port 8082): patient profiles and receptionist-to-doctor assignments.
 * Owns the {@code users} schema. Design document 9.4; SRS 4.2 and FR-APT-10.
 */
@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
