package com.example.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;

import java.util.Set;

@Configuration
public class PaginationConfig {

    public static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "status");

    @Bean
    public PageableHandlerMethodArgumentResolverCustomizer pageableCustomizer() {
        return resolve -> {
            resolve.setFallbackPageable(PageRequest.of(0, 10));
            resolve.setMaxPageSize(100);
        };
    }

    public static void validateSort(Sort sort) {
        if (sort.isUnsorted()) return;
        for (Sort.Order order : sort) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new IllegalStateException(
                        "Invalid sort field: " + order.getProperty() +
                                ". Allowed: " + ALLOWED_SORT_FIELDS
                );
            }
        }
    }
}
