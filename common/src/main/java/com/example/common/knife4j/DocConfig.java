package com.example.common.knife4j;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DocConfig {

    @Bean
    public OpenAPI springOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("接口文档")
                .description("项目接口文档")
                .version("0.0.1")
                .termsOfService("https://doc.xiaominfo.com")
                .contact(new io.swagger.v3.oas.models.info.Contact()
                        .name("黄家力")
                        .email("3398000671@qq.com")
                        .url("http://localhost:8084/"))
        );
    }


//    @Bean
//    public GroupedOpenApi commonApi() {
//        return GroupedOpenApi.builder()
//                .group("common-api")           // 分组名称
//                .packagesToScan("com.shizhan.api")  // 扫描指定的包路径
//                .build();
//    }
}
