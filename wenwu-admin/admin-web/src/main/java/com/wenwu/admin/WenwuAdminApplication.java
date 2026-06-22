package com.wenwu.admin;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableAspectJAutoProxy
@EntityScan(basePackages = {
        "com.wenwu.admin.auth.model.entity",
        "com.wenwu.admin.system.model.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.wenwu.admin.auth.repository",
        "com.wenwu.admin.system.repository"
})
@OpenAPIDefinition(info = @Info(
        title = "海外藏中国文物知识管理 - 后台管理 API",
        version = "1.0",
        description = "后台管理子系统 RESTful API 文档"))
public class WenwuAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(WenwuAdminApplication.class, args);
    }
}
