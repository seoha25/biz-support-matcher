package com.bizsupportmatcher.backend.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Biz Support Matcher API")
                        .description("공공데이터 기반 맞춤형 지원사업 매칭 서비스 API")
                        .version("v1.0.0"));
    }
}