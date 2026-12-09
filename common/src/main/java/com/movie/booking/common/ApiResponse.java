package com.movie.booking.common;

public record ApiResponse<T>(boolean isSucess, T data, String error) {
}
