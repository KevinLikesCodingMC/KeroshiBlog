package org.keroshi.keroshiblog.repository;

import org.junit.jupiter.api.Test;
import org.keroshi.keroshiblog.domain.Article;
import org.keroshi.keroshiblog.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties =
		"spring.datasource.url=jdbc:h2:mem:article-repository-test")
@Transactional
class ArticleRepositoryTest {
	@Autowired
	private ArticleRepository articleRepository;

	@Autowired
	private UserRepository userRepository;

	@Test
	void findsOnlyPublishedArticlesNewestFirst() {
		User author = createAuthor();
		articleRepository.saveAll(List.of(
				createArticle(author, "older", "2026-10-28T10:00:00Z", false),
				createArticle(author, "draft", "2026-10-30T10:00:00Z", true),
				createArticle(author, "newer", "2026-10-29T10:00:00Z", false),
				createArticle(author, "same-time", "2026-10-29T10:00:00Z", false)
		));

		var first = articleRepository.findByHiddenFalseOrderByCreateTimeDescIdDesc(PageRequest.of(0, 2));
		var second = articleRepository.findByHiddenFalseOrderByCreateTimeDescIdDesc(PageRequest.of(1, 2));
		assertEquals(3, first.getTotalElements());
		assertEquals(List.of("same-time", "newer"), first.map(Article::getName).getContent());
		assertEquals(List.of("older"), second.map(Article::getName).getContent());
	}

	private User createAuthor() {
		User user = new User();
		user.setUsername("public-list-author");
		user.setUsernameNormalized("public-list-author");
		user.setPasswordHash("test-password-hash");
		user.setRegisterTime(Instant.parse("2026-10-01T00:00:00Z"));
		return userRepository.save(user);
	}

	private Article createArticle(
			User author,
			String name,
			String createTime,
			boolean hidden
	) {
		Article article = new Article();
		article.setName(name);
		article.setAuthor(author);
		article.setCreateTime(Instant.parse(createTime));
		article.setUpdateTime(Instant.parse(createTime));
		article.setHidden(hidden);
		return article;
	}
}
