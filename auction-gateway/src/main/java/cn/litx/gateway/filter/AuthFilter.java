package cn.litx.gateway.filter;

import cn.litx.common.dto.UserDTO;
import cn.litx.common.enums.UserStatus;
import cn.litx.common.utils.JwtUtil;
import cn.litx.common.utils.Result;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Autowired
    private LockedUserStore lockedUserStore;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/auth/code",
            "/auth/captcha",
            "/auth/captcha/verify",
            "/auth/register",
            "/auth/login",
            "/auth/resetPassword",
            "/product/list",
            "/product/category/list",
            "/bid/records",
            "/bid/ws/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/doc.html",
            "/webjars/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String path = request.getURI().getPath();

        for (String excludePath : EXCLUDE_PATHS) {
            if (pathMatcher.match(excludePath, path)) {
                return chain.filter(exchange);
            }
        }

        String method = request.getMethod() != null ? request.getMethod().name() : "";
        if ("GET".equalsIgnoreCase(method) && path.matches("^/product/\\d+$")) {
            return chain.filter(exchange);
        }

        String token = request.getHeaders().getFirst("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token == null || token.isEmpty()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

        try {
            Claims claims = jwtUtil.parseToken(token);
            String userId = claims.get("userId").toString();
            String role = claims.get("role") == null ? "" : claims.get("role").toString();
            Date issuedAt = claims.getIssuedAt();

            Long uid = Long.valueOf(userId);

            Long lockTimestamp = lockedUserStore.getLockTimestamp(uid);
            if (lockTimestamp != null) {
                if (issuedAt != null && issuedAt.getTime() < lockTimestamp) {
                    log.warn("用户已被锁定，拒绝请求: userId={}, path={}", uid, path);
                    response.setStatusCode(HttpStatus.valueOf(423));
                    return response.setComplete();
                }
            }

            return checkAndForward(exchange, chain, request, uid, role);

        } catch (Exception e) {
            log.error("Token 校验失败: {}, path: {}", e.getMessage(), path);
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }
    }

    private Mono<Void> checkAndForward(ServerWebExchange exchange, GatewayFilterChain chain,
                                        ServerHttpRequest request, Long uid, String role) {
        return webClientBuilder.build()
                .get()
                .uri("lb://auction-user/user/info/{id}", uid)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Result<UserDTO>>() {})
                .flatMap(result -> {
                    if (result.getCode() == 200 && result.getData() != null) {
                        UserDTO user = result.getData();
                        if (user.getStatus() != null && user.getStatus() == UserStatus.LOCKED
                                && user.getLockTime() != null) {
                            long lockEpoch = user.getLockTime()
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli();
                            lockedUserStore.addLockedUser(uid, lockEpoch);
                            ServerHttpResponse response = exchange.getResponse();
                            log.warn("用户已被锁定，拒绝请求: userId={}, path={}", uid,
                                    request.getURI().getPath());
                            response.setStatusCode(HttpStatus.valueOf(423));
                            return response.setComplete();
                        } else {
                            lockedUserStore.removeLockedUser(uid);
                        }
                    }
                    ServerHttpRequest mutatedRequest = request.mutate()
                            .header("userId", uid.toString())
                            .header("role", role)
                            .build();
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                })
                .onErrorResume(e -> {
                    log.warn("检查锁定状态失败，放行请求: userId={}, error={}", uid, e.getMessage());
                    ServerHttpRequest mutatedRequest = request.mutate()
                            .header("userId", uid.toString())
                            .header("role", role)
                            .build();
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                });
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
