package com.wtn.kafka.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
public class MarksConsumerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarksConsumerApplication.class, args);
    }
}

@Service
class StudentEventsConsumer {
    private static final Logger log = LoggerFactory.getLogger(StudentEventsConsumer.class);
    private final List<String> receivedEvents = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void onStudentRegistered(String message) {
        log.info("Received student registration event in Marks Service: {}", message);
        receivedEvents.add(message);
    }

    public List<String> getReceivedEvents() {
        return receivedEvents;
    }
}

@RestController
@RequestMapping("/api/marks/events")
class EventsController {
    private final StudentEventsConsumer consumer;
    EventsController(StudentEventsConsumer consumer) { this.consumer = consumer; }

    @GetMapping
    public List<String> getEvents() {
        return consumer.getReceivedEvents();
    }
}
