package com.malgn.content.service;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.malgn.content.domain.Content;
import com.malgn.content.domain.ContentRepository;
import com.malgn.content.dto.request.ContentCreateRequest;
import com.malgn.content.dto.request.ContentUpdateRequest;
import com.malgn.content.dto.response.ContentListResponse;
import com.malgn.content.dto.response.ContentResponse;
import com.malgn.exception.CustomException;
import com.malgn.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContentService {

	private final ContentRepository contentRepository;

	// 콘텐츠 추가
	@Transactional
	public ContentResponse create(ContentCreateRequest request, Authentication authentication) {
		String username = authentication.getName();
		Content content	= Content.create(
			request.title(),
			request.description(),
			username
		);
		Content savedContent = contentRepository.save(content);
		return ContentResponse.from(savedContent);
	}

	// 콘텐츠 목록 조회
	@Transactional(readOnly = true)
	public Page<ContentListResponse> getContents(Pageable pageable) {
		return contentRepository.findAll(pageable)
			.map(ContentListResponse::from);
	}

	// 콘텐츠 상세 조회
	@Transactional
	public ContentResponse getContent(Long contentId) {
		Content content = contentRepository.findById(contentId)
			.orElseThrow(() -> new CustomException(ErrorCode.CONTENT_NOT_FOUND));

		content.increaseViewCount();

		return ContentResponse.from(content);
	}

	// 콘텐츠 수정
	@Transactional
	public ContentResponse update(Long contentId, ContentUpdateRequest request, Authentication authentication) {
		Content content = contentRepository.findById(contentId)
			.orElseThrow(() -> new CustomException(ErrorCode.CONTENT_NOT_FOUND));

		validateOwnerOrAdmin(content, authentication);

		String username = authentication.getName();

		content.update(
			request.title(),
			request.description(),
			username
		);

		return ContentResponse.from(content);
	}

	// 콘텐츠 삭제
	@Transactional
	public void delete(Long contentId, Authentication authentication) {
		Content content = contentRepository.findById(contentId)
			.orElseThrow(() -> new CustomException(ErrorCode.CONTENT_NOT_FOUND));

		validateOwnerOrAdmin(content, authentication);

		contentRepository.delete(content);
	}


	private void validateOwnerOrAdmin(Content content, Authentication authentication) {
		String currentUsername = authentication.getName();

		boolean isAdmin = authentication.getAuthorities().stream()
			.anyMatch(a -> Objects.requireNonNull(a.getAuthority()).equals("ROLE_ADMIN"));

		if (isAdmin) return;

		if (!content.getCreatedBy().equals(currentUsername)) {
			throw new CustomException(ErrorCode.FORBIDDEN);
		}
	}
}
