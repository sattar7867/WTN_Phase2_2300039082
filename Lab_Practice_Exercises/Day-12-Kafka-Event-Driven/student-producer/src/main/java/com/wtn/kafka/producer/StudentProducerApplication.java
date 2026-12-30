package com.wtn.kafka.producer;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@SpringBootApplication
public class StudentProducerApplication {
    public static final String TOPIC = "student-events";

    public static void main(String[] args) {
        SpringApplication.run(StudentProducerApplication.class, args);
    }

    @Bean
    NewTopic studentEventsTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }
}

@RestController
@RequestMapping("/api/students")
class StudentRegistrationEventController {
    private final KafkaTemplate<String, String> kafkaTemplate;

    StudentRegistrationEventController(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> student) {
        String eventJson = String.format(
                "{\"eventType\":\"STUDENT_REGISTERED\",\"studentId\":\"%s\",\"studentName\":\"%s\",\"department\":\"%s\",\"timestamp\":\"%s\"}",
                student.getOrDefault("studentId", "N/A"),
                student.getOrDefault("studentName", "Unknown"),
                student.getOrDefault("department", "GEN"),
                Instant.now().toString()
        );
        kafkaTemplate.send(StudentProducerApplication.TOPIC, String.valueOf(student.getOrDefault("studentId", "0")), eventJson);
        return Map.of("status", "PUBLISHED", "topic", StudentProducerApplication.TOPIC, "payload", eventJson);
    }
}
