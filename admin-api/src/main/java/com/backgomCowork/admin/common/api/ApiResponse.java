// src/main/java/com/backgomCowork/admin/common/api/ApiResponse.java
package com.backgomCowork.admin.common.api;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ApiResponse<T> {

    private boolean success;

    /** ApiErrorCode.code 또는 도메인별 서브코드 */
    private String code;

    /** 한글 메시지 */
    private String messageKo;

    /** 영어 메시지 */
    private String messageEn;

    /** 실제 데이터 페이로드 (성공시) */
    private T data;

    /** 에러 상세 (실패시) */
    private ApiProblem error;

    /** 타임스탬프 (ISO) */
    private Instant timestamp;

    /** 요청 path (선택) */
    private String path;

    /** 추후 트레이싱/로깅용 */
    private String traceId;

    // ---------- 정적 팩토리 ----------

    public static <T> ApiResponse<T> success(T data) {
        var c = ApiErrorCode.OK;
        return ApiResponse.<T>builder()
                .success(true)
                .code(c.getCode())
                .messageKo(c.getMessageKo())
                .messageEn(c.getMessageEn())
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> success(T data, String messageKo, String messageEn) {
        return ApiResponse.<T>builder()
                .success(true)
                .code(ApiErrorCode.OK.getCode())
                .messageKo(messageKo)
                .messageEn(messageEn)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> error(ApiErrorCode code, String detail) {
        return error(code, detail, null);
    }

    public static <T> ApiResponse<T> error(ApiErrorCode code, String detail,
                                           Iterable<FieldErrorInfo> fieldErrors) {

        ApiProblem.ApiProblemBuilder pb = ApiProblem.builder()
                .code(code.getCode())
                .messageKo(code.getMessageKo())
                .messageEn(code.getMessageEn())
                .aiHint(code.getAiHint())
                .detail(detail);

        if (fieldErrors != null) {
            pb.fieldErrors(fieldErrors instanceof java.util.List
                    ? (java.util.List<FieldErrorInfo>) fieldErrors
                    : new java.util.ArrayList<>() {{
                fieldErrors.forEach(this::add);
            }});
        }

        return ApiResponse.<T>builder()
                .success(false)
                .code(code.getCode())
                .messageKo(code.getMessageKo())
                .messageEn(code.getMessageEn())
                .error(pb.build())
                .timestamp(Instant.now())
                .build();
    }
}
