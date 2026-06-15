package com.example.Company.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    // create a queue storing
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


    //give instance of RabbitTemplate
    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(josnMessageConverter());
        return rabbitTemplate;
    }


}
