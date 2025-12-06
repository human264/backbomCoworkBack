package com.backgomCowork.admin.persistence.mapper;

import com.backgomCowork.core.domain.DocumentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DocumentMapper {

    // parent_id = ? 인 문서들
    List<DocumentEntity> findByParentIdOrderByOrdAsc(@Param("parentId") String parentId);

    // parent_id IS NULL 인 루트 문서들
    List<DocumentEntity> findByParentIdIsNullOrderByOrdAsc();
}