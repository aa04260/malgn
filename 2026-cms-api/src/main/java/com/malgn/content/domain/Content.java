package com.malgn.content.domain;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "CONTENTS")
@NoArgsConstructor
public class Content {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "TITLE", nullable = false, length = 100)
	private String title;

	@Column(name = "DESCRIPTION")
	private String description;

	@Column(name = "VIEW_COUNT", nullable = false)
	private Long viewCount;

	@Column(name = "CREATED_DATE")
	private LocalDateTime createdDate;

	@Column(name = "CREATED_BY", nullable = false, length = 50)
	private String createdBy;

	@Column(name = "LAST_MODIFIED_DATE")
	private LocalDateTime lastModifiedDate;

	@Column(name = "LAST_MODIFIED_BY", length = 50)
	private String lastModifiedBy;

	private Content(String title, String description, String createdBy) {
		this.title = title;
		this.description = description;
		this.viewCount = 0L;
		this.createdDate = LocalDateTime.now();
		this.createdBy = createdBy;
	}

	public static Content create(String title, String description, String createdBy) {
		return new Content(title, description, createdBy);
	}

	public void update(String title, String description, String modifiedBy) {
		this.title = title;
		this.description = description;
		this.lastModifiedDate = LocalDateTime.now();
		this.lastModifiedBy = modifiedBy;
	}

	public void increaseViewCount() {
		this.viewCount = this.viewCount + 1;
	}
}