// src/main/java/com/backgomCowork/admin/admin/api/AdminDocsController.java
package com.backgomCowork.admin.admin.api;

import com.backgomCowork.admin.common.api.ApiResponse;
import com.backgomCowork.admin.repo.DocumentRepository;
import com.backgomCowork.core.dto.DocumentDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/docs")
public class AdminDocsController {

    private final DocumentRepository repo;

    @GetMapping
    public ApiResponse<List<DocumentDtos.DocView>> list(@RequestParam(required = false) String parentId) {
        var list = (parentId == null)
                ? repo.findByParentIdIsNullOrderByOrdAsc()
                : repo.findByParentIdOrderByOrdAsc(parentId);

        var views = list.stream()
                .map(d -> new DocumentDtos.DocView(
                        d.getId(), d.getTitle(), d.getIcon(), d.getParentId(), d.getContent(),
                        d.getType(), d.getDate(), d.isStarred(), d.getOrd(),
                        d.getCreatedAt(), d.getUpdatedAt()
                ))
                .toList();

        return ApiResponse.success(views,
                "문서 목록 조회에 성공했습니다.",
                "Documents fetched successfully.");
    }
}
