package com.dcossua.ledger.infrastructure.web.dto;

import com.dcossua.ledger.application.PagedResult;
import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <D, T> PageResponse<T> from(PagedResult<D> result, Function<D, T> mapper) {
        List<T> items = result.items().stream().map(mapper).toList();
        int totalPages = (int) Math.ceil((double) result.totalElements() / result.size());
        return new PageResponse<>(items, result.page(), result.size(),
                result.totalElements(), totalPages);
    }
}