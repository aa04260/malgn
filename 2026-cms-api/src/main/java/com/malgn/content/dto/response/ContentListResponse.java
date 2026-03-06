package com.malgn.content.dto.response;

import java.time.LocalDateTime;

import com.malgn.content.domain.Content;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "콘텐츠 목록 항목 응답")
public record ContentListResponse(

	@Schema(description = "콘텐츠 ID", example = "1")
	Long id,

	@Schema(description = "콘텐츠 제목", example = "첫 번째 콘텐츠")
	String title,

	@Schema(description = "조회수", example = "3")
	Long viewCount,

	@Schema(description = "생성일시", example = "2026-03-05T18:10:30")
	LocalDateTime createdDate,

	@Schema(description = "생성자", example = "seed-admin")
	String createdBy
) {
	public static ContentListResponse from(Content content) {
		return new ContentListResponse(
			content.getId(),
			content.getTitle(),
			content.getViewCount(),
			content.getCreatedDate(),
			content.getCreatedBy()
		);
	}
}
