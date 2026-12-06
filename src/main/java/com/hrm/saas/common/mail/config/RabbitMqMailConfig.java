package com.hrm.saas.common.mail.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqMailConfig {

    public static final String MAIL_EXCHANGE = "hrm.mail.exchange";
    public static final String MAIL_QUEUE = "hrm.mail.queue";
    public static final String MAIL_ROUTING_KEY = "hrm.mail.send";

    public static final String MAIL_DLX = "hrm.mail.dlx";
    public static final String MAIL_DLQ = "hrm.mail.dlq";
    public static final String MAIL_DLQ_ROUTING_KEY = "hrm.mail.dead";

    @Bean
    public DirectExchange mailExchange() {
        return new DirectExchange(MAIL_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange mailDeadLetterExchange() {
        return new DirectExchange(MAIL_DLX, true, false);
    }

    @Bean
    public Queue mailQueue() {
        return QueueBuilder.durable(MAIL_QUEUE)
                .withArgument("x-dead-letter-exchange", MAIL_DLX)
                .withArgument("x-dead-letter-routing-key", MAIL_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue mailDeadLetterQueue() {
        return QueueBuilder.durable(MAIL_DLQ).build();
    }

    @Bean
    public Binding mailBinding(Queue mailQueue, DirectExchange mailExchange) {
        return BindingBuilder.bind(mailQueue).to(mailExchange).with(MAIL_ROUTING_KEY);
    }

    @Bean
    public Binding mailDlqBinding(Queue mailDeadLetterQueue, DirectExchange mailDeadLetterExchange) {
        return BindingBuilder.bind(mailDeadLetterQueue).to(mailDeadLetterExchange).with(MAIL_DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
