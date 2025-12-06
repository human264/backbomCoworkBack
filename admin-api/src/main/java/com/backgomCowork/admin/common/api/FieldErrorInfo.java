// src/main/java/com/backgomCowork/admin/common/api/FieldErrorInfo.java
package com.backgomCowork.admin.common.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FieldErrorInfo {
    private String field;   // ex: "email"
    private String code;    // ex: "NotBlank"
    private String message; // ex: "must not be blank"
}
