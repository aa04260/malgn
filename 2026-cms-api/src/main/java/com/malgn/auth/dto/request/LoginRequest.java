package com.malgn.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "로그인 요청")
public record LoginRequest(
	@Schema(description = "로그인 아이디")
	@NotBlank
	String username,

	@Schema(description = "비밀번호")
	@NotBlank
	String password
) {
}
