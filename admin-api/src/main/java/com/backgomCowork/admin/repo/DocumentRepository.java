package com.backgomCowork.admin.repo;

import com.backgomCowork.admin.persistence.mapper.DocumentMapper;
import com.backgomCowork.core.domain.DocumentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DocumentRepository {

    private final DocumentMapper mapper;

    public List<DocumentEntity> findByParentIdOrderByOrdAsc(String parentId) {
        return mapper.findByParentIdOrderByOrdAsc(parentId);
    }

    public List<DocumentEntity> findByParentIdIsNullOrderByOrdAsc() {
        // ✅ 이름을 Mapper와 맞춰줌
        return mapper.findByParentIdIsNullOrderByOrdAsc();
    }
}
