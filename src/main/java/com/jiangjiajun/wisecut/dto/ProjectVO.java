package com.jiangjiajun.wisecut.dto;

import com.jiangjiajun.wisecut.entity.Project;

import java.time.LocalDateTime;

public record ProjectVO(
        Long id,
        String name,
        String description,
        String coverUrl,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ProjectVO from(Project p) {
        return new ProjectVO(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getCoverUrl(),
                p.getStatus(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
