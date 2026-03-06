package com.malgn.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "로그인 응답")
public record LoginResponse(
	@Schema(description = "Access Token")
	String accessToken,

	@Schema(description = "토큰 타입")
	String tokenType
) {
}
