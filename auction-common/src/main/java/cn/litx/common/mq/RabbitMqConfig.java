package cn.litx.common.mq;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }

    @Bean
    public TopicExchange auctionTopicExchange() {
        return new TopicExchange(MqConstants.TOPIC_EXCHANGE, true, false);
    }

    @Bean
    public Queue operationLogQueue() {
        return new Queue(MqConstants.QUEUE_OPERATION_LOG, true);
    }

    @Bean
    public Queue loginRecordQueue() {
        return new Queue(MqConstants.QUEUE_LOGIN_RECORD, true);
    }

    @Bean
    public Queue incrementStatQueue() {
        return new Queue(MqConstants.QUEUE_INCREMENT_STAT, true);
    }

    @Bean
    public Queue noticeQueue() {
        return new Queue(MqConstants.QUEUE_NOTICE, true);
    }

    @Bean
    public Binding operationLogBinding() {
        return BindingBuilder.bind(operationLogQueue())
                .to(auctionTopicExchange())
                .with(MqConstants.ROUTING_OPERATION_LOG);
    }

    @Bean
    public Binding loginRecordBinding() {
        return BindingBuilder.bind(loginRecordQueue())
                .to(auctionTopicExchange())
                .with(MqConstants.ROUTING_LOGIN_RECORD);
    }

    @Bean
    public Binding incrementStatBinding() {
        return BindingBuilder.bind(incrementStatQueue())
                .to(auctionTopicExchange())
                .with(MqConstants.ROUTING_INCREMENT_STAT);
    }

    @Bean
    public Binding noticeBinding() {
        return BindingBuilder.bind(noticeQueue())
                .to(auctionTopicExchange())
                .with(MqConstants.ROUTING_NOTICE);
    }
}
