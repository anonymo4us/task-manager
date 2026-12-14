package com.example.taskmanager.validation;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class SortValidator {

    public static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "status");

    public void validate(Sort sort) {
        if (sort == null || sort.isUnsorted()) {
            return;
        }

        for (Sort.Order order : sort) {
            String property = order.getProperty();
            if (!ALLOWED_SORT_FIELDS.contains(property)) {
                throw new IllegalArgumentException(
                        "Invalid sort field: " + property +
                                ". Allowed fields: " + ALLOWED_SORT_FIELDS);
            }
        }
    }
}