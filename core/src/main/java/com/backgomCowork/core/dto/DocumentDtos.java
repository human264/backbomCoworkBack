package com.backgomCowork.core.dto;


import com.backgomCowork.core.domain.ViewType;

import java.time.Instant;

public class DocumentDtos {
    public record DocView(
            String id,
            String title,
            String icon,
            String parentId,
            String content,
            ViewType type,
            String date,
            boolean starred,
            int order,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
