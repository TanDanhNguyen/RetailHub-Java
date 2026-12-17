package com.retailhub.application.dto.query.category;

import com.retailhub.common.pagination.PageRequest;

public record CategorySearchCriteria(
        PageRequest pageRequest,
        Boolean active
) {
    public CategorySearchCriteria {
        if (pageRequest == null) {
            pageRequest = PageRequest.defaultRequest();
        }
    }
}