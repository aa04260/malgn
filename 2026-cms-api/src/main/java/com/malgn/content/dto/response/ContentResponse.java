package com.malgn.content.dto.response;

import java.time.LocalDateTime;

import com.malgn.content.domain.Content;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "콘텐츠 상세 응답")
public record ContentResponse(

	@Schema(description = "콘텐츠 ID")
	Long id,

	@Schema(description = "콘텐츠 제목")
	String title,

	@Schema(description = "콘텐츠 내용")
	String description,

	@Schema(description = "조회수")
	Long viewCount,

	@Schema(description = "생성일시")
	LocalDateTime createdDate,

	@Schema(description = "생성자")
	String createdBy,

	@Schema(description = "수정일시")
	LocalDateTime lastModifiedDate,

	@Schema(description = "수정자")
	String lastModifiedBy
) {
	public static ContentResponse from(Content content) {
		return new ContentResponse(
			content.getId(),
			content.getTitle(),
			content.getDescription(),
			content.getViewCount(),
			content.getCreatedDate(),
			content.getCreatedBy(),
			content.getLastModifiedDate(),
			content.getLastModifiedBy()
		);
	}
}
