package com.dev.assessment.utility;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class Utility {
    public Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Order.asc("id"));
        }

        String[] parts = sortParam.split(",", 2);
        String field = parts[0].trim();
        String dir = (parts.length > 1 ? parts[1].trim().toLowerCase() : "asc");
        return "desc".equals(dir) ? Sort.by(Sort.Order.desc(field)) : Sort.by(Sort.Order.asc(field));
    }
}
