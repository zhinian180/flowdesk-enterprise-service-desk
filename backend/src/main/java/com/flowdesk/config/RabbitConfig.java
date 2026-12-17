package com.flowdesk.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "flowdesk.events";
    public static final String QUEUE = "flowdesk.notifications";
    @Bean public TopicExchange flowdeskExchange() { return new TopicExchange(EXCHANGE, true, false); }
    @Bean public Queue notificationQueue() { return new Queue(QUEUE, true); }
    @Bean public Binding notificationBinding(Queue notificationQueue, TopicExchange flowdeskExchange) {
        return BindingBuilder.bind(notificationQueue).to(flowdeskExchange).with("ticket.*");
    }
    @Bean public MessageConverter rabbitMessageConverter(ObjectMapper mapper) { return new Jackson2JsonMessageConverter(mapper); }
    @Bean public RabbitTemplate rabbitTemplate(ConnectionFactory factory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(factory); template.setMessageConverter(converter); return template;
    }
}
