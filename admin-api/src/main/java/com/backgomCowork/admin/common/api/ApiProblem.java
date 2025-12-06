// src/main/java/com/backgomCowork/admin/common/api/ApiProblem.java
package com.backgomCowork.admin.common.api;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ApiProblem {
    /** ApiErrorCode.code */
    private String code;

    /** 사람이 보는 한글 메시지 */
    private String messageKo;

    /** 사람이 보는 영어 메시지 */
    private String messageEn;

    /** AI에게 주는 힌트(짧은 키워드) */
    private String aiHint;

    /** 추가 상세(로그/디버그/HINT) */
    private String detail;

    /** 필드 검증 에러 목록 */
    private List<FieldErrorInfo> fieldErrors;
}
