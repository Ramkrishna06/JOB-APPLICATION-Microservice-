package com.example.ReviewMS.Reviews.messaging;

import com.thoughtworks.xstream.core.JVM;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedList;


@Configuration
public class RabbitMQConfig {

    // create a queue storing

//    Java Queue (java.util.Queue):
//    ──────────────────────────────
//    Queue<T> queue = new LinkedList<>()
//
//    Lives in JVM MEMORY
//    ────────────────────
//    exists inside your application
//    lost when app restarts ❌
//    only ONE application can use it
//    no network involved
//    just a data structure
//
//    RabbitMQ Queue:
//    ────────────────
//    new Queue("companyRatingQueue")
//
//    Lives in RABBITMQ SERVER
//    ─────────────────────────
//    exists outside your application
//    survives app restart ✅
//    MULTIPLE applications can use it
//    ReviewMS writes → network → RabbitMQ
//    CompanyMS reads → network → RabbitMQ

    @Bean
    public Queue companyRatingQueue() {
        return new Queue("companyRatingQueue");
    }

//    Problem without converter:
//    ───────────────────────────
//    RabbitMQ sends messages as BYTES
//    Java objects need to be converted!
//
//    ReviewMessage object
//      ↓
//    how to send via RabbitMQ?
//
//    Jackson2JsonMessageConverter:
//            ──────────────────────────────
//    Java Object → JSON → Bytes → Queue
//      ↓
//    Queue → Bytes → JSON → Java Object
//
//    ReviewMessage         RabbitMQ
//    {                →   "{companyId:1,
//        companyId: 1        rating: 4.5}"
//    rating: 4.5    ←
//}
//
//Serialization   ✅
//Deserialization
    @Bean
    public MessageConverter josnMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

//    ConnectionFactory provides:
//   ────────────────────────────
//    host     = localhost
//    port     = 5672
//    username = guest
//    password = guest
//    ConnectionFactory manages
//    connections to RabbitMQ:
//    give instance of RabbitTemplete to send message to rabbitmq server where queue is available
//    connection factory provide connection details to rabbitmq server
//    and message is send wy converting it into byte using converter
    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(josnMessageConverter());
        return rabbitTemplate;
    }
}
