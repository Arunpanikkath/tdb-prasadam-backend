package com.tdb.prasadam.common;

import java.util.List;

/** The body of every error response. */
public record ApiError(Body error) {

    public record Body(String code, String message, List<Detail> details) {}

    public record Detail(String field, String issue) {}

    static ApiError of(String code, String message, List<Detail> details) {
        return new ApiError(new Body(code, message, details));
    }
}
