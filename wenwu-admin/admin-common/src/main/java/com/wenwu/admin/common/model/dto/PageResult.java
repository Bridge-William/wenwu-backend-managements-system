package com.wenwu.admin.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * 通用分页响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private long total;
    private int page;
    private int size;
    private List<T> records;

    /** 空页 */
    public static <T> PageResult<T> empty(int page, int size) {
        return PageResult.<T>builder()
                .total(0)
                .page(page)
                .size(size)
                .records(Collections.emptyList())
                .build();
    }
}
