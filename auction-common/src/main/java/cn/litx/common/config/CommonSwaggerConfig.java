package cn.litx.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 通用的 Swagger/Knife4j 配置类
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CommonSwaggerConfig {

    @Value("${spring.application.name:Online Auction Service}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("网上在线拍卖系统 - " + applicationName)
                        .description("基于 Spring Cloud 微服务架构的网上在线拍卖系统接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("litx")
                                .email("x@litx.cn")));
    }
}
