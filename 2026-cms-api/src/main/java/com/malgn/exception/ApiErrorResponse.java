package com.malgn.exception;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "공통 에러 응답")
public record ApiErrorResponse(
	@Schema(description = "에러 코드")
	String code,

	@Schema(description = "HTTP 상태 코드")
	int status,

	@Schema(description = "에러 메시지")
	String message,

	@Schema(description = "요청 경로")
	String path,

	@Schema(description = "에러 발생 시각")
	LocalDateTime timestamp
) {
	public static ApiErrorResponse from(ErrorCode errorCode, String path) {
		return new ApiErrorResponse(
			errorCode.name(),
			errorCode.getHttpStatus().value(),
			errorCode.getMessage(),
			path,
			LocalDateTime.now()
		);
	}

	public static ApiErrorResponse of(String code, int status, String message, String path) {
		return new ApiErrorResponse(code, status, message, path, LocalDateTime.now());
	}
}
