package com.tdb.prasadam.common;

import java.util.List;
import org.springframework.http.HttpStatus;

/** A request the service refuses, carrying what the client needs to know about it. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final List<ApiError.Detail> details;

    private ApiException(HttpStatus status, String code, String message, List<ApiError.Detail> details) {
        super(message);
        this.status = status;
        this.code = code;
        this.details = details;
    }

    /** 400: a field is invalid in a way annotations cannot express. */
    public static ApiException invalid(String field, String issue) {
        return new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Request is invalid",
                List.of(new ApiError.Detail(field, issue)));
    }

    /** 404: the resource named in the path does not exist. */
    public static ApiException notFound(String what, long id) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", what + " " + id + " not found", List.of());
    }

    /** 409: the request clashes with the current state. */
    public static ApiException conflict(String code, String message) {
        return new ApiException(HttpStatus.CONFLICT, code, message, List.of());
    }

    /** 422: the request is well formed, but the business rules do not allow it. */
    public static ApiException unprocessable(String code, String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, code, message, List.of());
    }

    HttpStatus status() {
        return status;
    }

    ApiError body() {
        return ApiError.of(code, getMessage(), details);
    }
}
