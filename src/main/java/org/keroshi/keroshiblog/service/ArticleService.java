package org.keroshi.keroshiblog.service;

import org.keroshi.keroshiblog.domain.Article;
import org.keroshi.keroshiblog.domain.User;
import org.keroshi.keroshiblog.repository.ArticleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {
	private final ArticleRepository articleRepository;
	public ArticleService(
			ArticleRepository articleRepository
	) {
		this.articleRepository = articleRepository;
	}

	public void saveArticle(Article article) {
		articleRepository.save(article);
	}

	public void createArticle(User user) {
		Article article = new Article();

		article.setName("Unnamed");
		article.setAuthor(user);
		article.setHidden(true);
		article.setCreateTime(Instant.now());
		article.setUpdateTime(Instant.now());

		saveArticle(article);
	}

	public Optional<Article> getArticleById(Long id) {
		return articleRepository.findById(id);
	}

	public List<Article> getAllArticles() {
		return this.articleRepository.findAll();
	}

	public Page<Article> getPublishedArticles(Pageable pageable) {
		return articleRepository.findByHiddenFalseOrderByCreateTimeDescIdDesc(pageable);
	}

	public List<Article> getArticlesByUserId(Long id) {
		return articleRepository.findByAuthorId(id);
	}
	public List<Article> getArticlesByUser(User user) {
		return articleRepository.findByAuthor(user);
	}

}
