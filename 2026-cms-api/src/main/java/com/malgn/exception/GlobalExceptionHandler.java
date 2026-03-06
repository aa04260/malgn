package com.malgn.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

	// 서비스,도메인에서 직접 던진 예외
	@ExceptionHandler(CustomException.class)
	public ResponseEntity<ApiErrorResponse> handleCustomException(
		CustomException exception,
		HttpServletRequest request
	) {
		ErrorCode errorCode = exception.getErrorCode();

		return ResponseEntity.status(errorCode.getHttpStatus())
			.body(ApiErrorResponse.from(errorCode, request.getRequestURI()));

	}

	// @Valid, DTO 검증 실패
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationException(
		MethodArgumentNotValidException exception,
		HttpServletRequest request
	) {
		String message = exception.getBindingResult().getFieldErrors().stream()
			.findFirst()
			.map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
			.orElse(ErrorCode.INVALID_INPUT.getMessage());

		return ResponseEntity.status(ErrorCode.INVALID_INPUT.getHttpStatus())
			.body(ApiErrorResponse.of(
				ErrorCode.INVALID_INPUT.name(),
				ErrorCode.INVALID_INPUT.getHttpStatus().value(),
				message,
				request.getRequestURI()
			));
	}

	// 요청 JSON 형식 오류
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleJsonParseException(
		HttpMessageNotReadableException exception,
		HttpServletRequest request
	) {
		return ResponseEntity.status(ErrorCode.INVALID_JSON.getHttpStatus())
			.body(ApiErrorResponse.from(ErrorCode.INVALID_JSON, request.getRequestURI()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleGenericException(
		Exception exception,
		HttpServletRequest request
	) {
		return ResponseEntity.status(ErrorCode.INTERNAL_SERVER_ERROR.getHttpStatus())
			.body(ApiErrorResponse.from(ErrorCode.INTERNAL_SERVER_ERROR, request.getRequestURI()));
	}


}
