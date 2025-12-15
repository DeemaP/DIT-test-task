package com.example.demo.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурационный класс приложения, который содержит ссылки на поля в application.properties для использования в других классах.
 */
@Data
@Configuration
public class AppConfig {

    /**
     * Максимальное количество потоков, которые параллельно могут обрабатывать запросы на печать.
     */
    @Value("${app.threads}")
    private int numberOfThreads;
}
