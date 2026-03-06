package com.malgn.content.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.malgn.content.dto.request.ContentCreateRequest;
import com.malgn.content.dto.request.ContentUpdateRequest;
import com.malgn.content.dto.response.ContentListResponse;
import com.malgn.content.dto.response.ContentResponse;
import com.malgn.content.service.ContentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "콘텐츠", description = "콘텐츠 CRUD API")
@RestController
@RequestMapping("/api/contents")
@RequiredArgsConstructor
public class ContentController {

	private final ContentService contentService;


	@Operation(summary = "콘텐츠 생성")
	@SecurityRequirement(name = "bearerAuth")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ContentResponse createContent(
		@Valid @RequestBody ContentCreateRequest request,
		Authentication authentication
	) {
		return contentService.create(request, authentication);
	}

	@Operation(summary = "콘텐츠 목록 조회(페이징)")
	@GetMapping
	public Page<ContentListResponse> getContents(
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
		return contentService.getContents(pageable);
	}

	@Operation(summary = "콘텐츠 상세 조회")
	@GetMapping("/{contentId}")
	public ContentResponse getContent(@PathVariable Long contentId){
		return contentService.getContent(contentId);
	}

	@Operation(summary = "콘텐츠 수정")
	@SecurityRequirement(name = "bearerAuth")
	@PutMapping("/{contentId}")
	public ContentResponse updateContent(
		@PathVariable Long contentId,
		@Valid @RequestBody ContentUpdateRequest request,
		Authentication authentication
	){
		return contentService.update(contentId, request, authentication);
	}

	@Operation(summary = "콘텐츠 삭제")
	@SecurityRequirement(name = "bearerAuth")
	@DeleteMapping("/{contentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteContent(
		@PathVariable Long contentId,
		Authentication authentication
	){
		contentService.delete(contentId, authentication);
	}
}
