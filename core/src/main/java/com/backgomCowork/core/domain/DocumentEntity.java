package com.backgomCowork.core.domain;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentEntity {

    // documents.id
    private String id;

    // documents.title
    private String title;

    // documents.icon
    private String icon;

    // documents.parent_id
    private String parentId;

    // documents.content (DB에서는 text/longtext)
    private String content;

    // documents.type (varchar(32) - enum 이름으로 저장/조회)
    private ViewType type;

    // documents.date (YYYY-MM-DD)
    private String date;

    // documents.starred
    private boolean starred;

    // documents.ord
    private int ord;

    // documents.created_at
    private Instant createdAt;

    // documents.updated_at
    private Instant updatedAt;

    /**
     * JPA의 @PrePersist 를 대체하고 싶으면
     * 서비스/유즈케이스에서 insert 전에 이 메서드를 호출해서 기본값 세팅.
     */
    public void initDefaultsForInsert() {
        var now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (title == null) title = "Untitled";
        if (icon == null) icon = "📄";
        if (type == null) type = ViewType.page;
        if (content == null) content = "<p><br/></p>";
    }

    /**
     * 업데이트 시 updatedAt만 갱신하고 싶을 때 호출
     */
    public void touchUpdatedAt() {
        this.updatedAt = Instant.now();
    }
}
