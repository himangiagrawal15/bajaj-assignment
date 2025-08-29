package com.bajaj.assignment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootApplication
public class BajajAssignmentApplication implements CommandLineRunner {

    @Autowired
    private WebhookService webhookService;

    public static void main(String[] args) {
        SpringApplication.run(BajajAssignmentApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        webhookService.executeAssignment();
    }
}