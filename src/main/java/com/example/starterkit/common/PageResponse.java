package com.example.starterkit.common;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 페이지네이션 응답을 프로젝트 전체에서 같은 모양으로 유지한다.
 * Page 객체를 그대로 노출하면 Spring Data 내부 구조에 API 스펙이 묶인다.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }
}
