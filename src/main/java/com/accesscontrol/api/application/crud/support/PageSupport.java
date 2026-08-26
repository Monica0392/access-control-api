package com.accesscontrol.api.application.crud.support;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageSupport {

    private PageSupport() {
    }

    public static Pageable of(Integer page, Integer size) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size < 1 ? 10 : Math.min(size, 100);
        return PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id"));
    }

    public static String like(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        return "%" + search.trim().toLowerCase() + "%";
    }
}
