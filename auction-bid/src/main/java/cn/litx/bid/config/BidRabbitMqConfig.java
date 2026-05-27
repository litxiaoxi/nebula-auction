package cn.litx.bid.config;

import cn.litx.common.mq.MqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BidRabbitMqConfig {

    @Bean
    public Queue noticeWebSocketRelayQueue() {
        return new Queue(MqConstants.QUEUE_NOTICE_WEBSOCKET_RELAY, true);
    }

    @Bean
    public Binding noticeWebSocketRelayBinding(TopicExchange auctionTopicExchange) {
        return BindingBuilder.bind(noticeWebSocketRelayQueue())
                .to(auctionTopicExchange)
                .with(MqConstants.ROUTING_NOTICE_WEBSOCKET_RELAY);
    }

    @Bean
    public Queue productStatsRelayQueue() {
        return new Queue(MqConstants.QUEUE_PRODUCT_STATS_RELAY, true);
    }

    @Bean
    public Binding productStatsRelayBinding(TopicExchange auctionTopicExchange) {
        return BindingBuilder.bind(productStatsRelayQueue())
                .to(auctionTopicExchange)
                .with(MqConstants.ROUTING_PRODUCT_STATS_RELAY);
    }

    @Bean
    public Queue productUpdateRelayQueue() {
        return new Queue(MqConstants.QUEUE_PRODUCT_UPDATE_RELAY, true);
    }

    @Bean
    public Binding productUpdateRelayBinding(TopicExchange auctionTopicExchange) {
        return BindingBuilder.bind(productUpdateRelayQueue())
                .to(auctionTopicExchange)
                .with(MqConstants.ROUTING_PRODUCT_UPDATE_RELAY);
    }
}
