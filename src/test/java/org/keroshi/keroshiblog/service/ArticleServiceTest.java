package org.keroshi.keroshiblog.service;

import org.junit.jupiter.api.Test;
import org.keroshi.keroshiblog.domain.Article;
import org.keroshi.keroshiblog.repository.ArticleRepository;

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
		when(repository.findByHiddenFalseOrderByCreateTimeDesc())
				.thenReturn(List.of(newer, older));

		List<Article> result = service.getPublishedArticles();

		assertEquals(List.of(newer, older), result);
		verify(repository).findByHiddenFalseOrderByCreateTimeDesc();
	}

	private Article articleAt(String name, String createTime) {
		Article article = new Article();
		article.setName(name);
		article.setCreateTime(Instant.parse(createTime));
		return article;
	}
}
