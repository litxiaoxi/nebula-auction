package cn.litx.common.mq;

public final class MqConstants {

    public static final String TOPIC_EXCHANGE = "auction.topic";

    public static final String QUEUE_OPERATION_LOG = "auction.operation.log";
    public static final String QUEUE_LOGIN_RECORD = "auction.login.record";
    public static final String QUEUE_INCREMENT_STAT = "auction.increment.stat";
    public static final String QUEUE_NOTICE = "auction.notice";
    public static final String QUEUE_NOTICE_WEBSOCKET_RELAY = "auction.notice.websocket.relay";
    public static final String QUEUE_PRODUCT_STATS_RELAY = "auction.product.stats.relay";
    public static final String QUEUE_PRODUCT_UPDATE_RELAY = "auction.product.update.relay";

    public static final String ROUTING_OPERATION_LOG = "auction.operation.log";
    public static final String ROUTING_LOGIN_RECORD = "auction.login.record";
    public static final String ROUTING_INCREMENT_STAT = "auction.increment.stat";
    public static final String ROUTING_NOTICE = "auction.notice";
    public static final String ROUTING_NOTICE_WEBSOCKET_RELAY = "auction.notice.ws.relay";
    public static final String ROUTING_PRODUCT_STATS_RELAY = "auction.product.stats.relay";
    public static final String ROUTING_PRODUCT_UPDATE_RELAY = "auction.product.update.relay";

    private MqConstants() {
    }
}
