package com.malgn.content.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "콘텐츠 수정 요청")
public record ContentUpdateRequest(
	@Schema(description = "수정할 콘텐츠 제목")
	@NotBlank(message = "title은 필수입니다")
	@Size(max = 100, message = "title은 최대 100글자까지 가능합니다")
	String title,

	@Schema(description = "수정할 콘텐츠 내용")
	String description) {
}
