package com.example.productdisplay;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 产品展示系统主应用类
 * Spring Boot应用程序入口点
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "产品展示系统 API",
        description = "基于数据库的Web产品展示系统RESTful API规范",
        version = "1.0.0",
        contact = @Contact(
            name = "产品展示系统团队",
            email = "support@productdisplay.com"
        )
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "本地开发服务器"),
        @Server(url = "http://localhost:8080/api/v1", description = "API v1端点")
    }
)
public class ProductDisplayApplication {

    private static final Logger logger = LoggerFactory.getLogger(ProductDisplayApplication.class);

    public static void main(String[] args) {
        // 设置系统属性
        System.setProperty("spring.application.name", "product-display");

        // 启动Spring Boot应用
        SpringApplication app = new SpringApplication(ProductDisplayApplication.class);

        // 设置默认配置
        app.setDefaultProperties(java.util.Map.of(
            "spring.jpa.open-in-view", "false",
            "spring.jpa.show-sql", "false"
        ));

        Environment env = app.run(args).getEnvironment();

        logApplicationStartup(env);
    }

    /**
     * 应用启动完成后的事件监听器
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("========================================");
        logger.info("产品展示系统启动完成！");
        logger.info("========================================");
        logger.info("系统功能:");
        logger.info("  • 产品列表查询 (支持分页、筛选)");
        logger.info("  • 产品详情查看");
        logger.info("  • 产品分类管理");
        logger.info("  • API文档自动生成");
        logger.info("  • 性能监控和健康检查");
        logger.info("========================================");
        logger.info("技术栈:");
        logger.info("  • Java 21");
        logger.info("  • Spring Boot 3.4.0");
        logger.info("  • Spring Data JPA");
        logger.info("  • H2 内存数据库");
        logger.info("  • Springdoc OpenAPI 3");
        logger.info("  • Spring Boot Actuator");
        logger.info("========================================");
    }

    /**
     * 记录应用启动信息
     */
    private static void logApplicationStartup(Environment env) {
        String protocol = "http";
        if (env.getProperty("server.ssl.key-store") != null) {
            protocol = "https";
        }

        String serverPort = env.getProperty("server.port");
        String contextPath = env.getProperty("server.servlet.context-path");
        if (contextPath == null || contextPath.isEmpty()) {
            contextPath = "";
        }

        String hostAddress = "localhost";
        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            logger.warn("无法确定主机地址: {}", e.getMessage());
        }

        logger.info("""

            ----------------------------------------------------------
            \t产品展示系统已启动！访问URLs:
            \t本地地址: \t\t{}://localhost:{}{}
            \t外部地址: \t\t{}://{}:{}{}
            \t配置文件: \t\t{}
            \tAPI文档: \t\t{}://localhost:{}{}/swagger-ui.html
            \t健康检查: \t\t{}://localhost:{}{}/actuator/health
            \tH2控制台: \t\t{}://localhost:{}{}/h2-console
            ----------------------------------------------------------""",
            protocol, serverPort, contextPath,
            protocol, hostAddress, serverPort, contextPath,
            env.getActiveProfiles().length == 0 ? "default" : String.join(", ", env.getActiveProfiles()),
            protocol, serverPort, contextPath,
            protocol, serverPort, contextPath,
            protocol, serverPort, contextPath
        );
    }
}