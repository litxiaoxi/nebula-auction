package cn.litx.common.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {

    public static final String TYPE_BID = "BID";
    public static final String TYPE_AUCTION_END = "AUCTION_END";
    public static final String TYPE_END_TIME_UPDATE = "END_TIME_UPDATE";
    public static final String TYPE_PRODUCT_STATS = "PRODUCT_STATS";
    public static final String TYPE_PRODUCT_UPDATE = "PRODUCT_UPDATE";
    public static final String TYPE_NOTIFICATION = "NOTIFICATION";

    private String type;
    private Long productId;
    private Long userId;
    private Object data;
}
