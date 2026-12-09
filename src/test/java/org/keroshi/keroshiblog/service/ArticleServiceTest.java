package org.keroshi.keroshiblog.service;

import org.junit.jupiter.api.Test;
import org.keroshi.keroshiblog.domain.Article;
import org.keroshi.keroshiblog.repository.ArticleRepository;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArticleServiceTest {
	@Test
	void returnsPublishedArticlesInRepositoryOrder() {
		ArticleRepository repository = mock(ArticleRepository.class);
		ArticleService service = new ArticleService(repository);
		Article newer = articleAt("newer", "2026-10-30T10:00:00Z");
		Article older = articleAt("older", "2026-10-29T10:00:00Z");
		var request = PageRequest.of(0, 2);
		var page = new PageImpl<>(List.of(newer, older), request, 3);
		when(repository.findByHiddenFalseOrderByCreateTimeDescIdDesc(request)).thenReturn(page);

		var result = service.getPublishedArticles(request);

		assertEquals(page, result);
		verify(repository).findByHiddenFalseOrderByCreateTimeDescIdDesc(request);
	}

	private Article articleAt(String name, String createTime) {
		Article article = new Article();
		article.setName(name);
		article.setCreateTime(Instant.parse(createTime));
		return article;
	}
}
