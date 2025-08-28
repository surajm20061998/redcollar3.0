package com.redcollar.manuf.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redcollar.manuf.messaging.RabbitMQProducer;

//Controller class is food for manual testing or debugging, so for the process related activities,
//we'll use producer directly
@RestController
public class RabbitMQController {
    @Autowired
    private final RabbitMQProducer rabbitMQProducer;

    @Autowired
    public RabbitMQController(RabbitMQProducer rabbitMQProducer) {
        this.rabbitMQProducer = rabbitMQProducer;
    }

    // @GetMapping("/send/{message}")
    @GetMapping("/send")
    public String sendMessage(@RequestParam String message) {
        // public String sendMessage(@PathVariable String message) {
        rabbitMQProducer.sendMessage(message);
        return "Message sent successfully!";
    }
}
