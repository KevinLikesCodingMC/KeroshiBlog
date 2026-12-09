package org.keroshi.keroshiblog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keroshi.keroshiblog.domain.Article;
import org.keroshi.keroshiblog.domain.User;
import org.keroshi.keroshiblog.repository.UserRepository;
import org.keroshi.keroshiblog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:article-management-test")
@Transactional
class ArticleManagementTest {
	@Autowired
	private WebApplicationContext context;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ArticleService articleService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = webAppContextSetup(context).build();
	}

	@Test
	void adminCanManageAllArticlesAndViewOwnArticlesSeparately() throws Exception {
		User admin = createUser("admin", true);
		User author = createUser("author", false);
		articleService.createArticle(admin);
		articleService.createArticle(author);

		var csrf = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "test-token");
		mockMvc.perform(get("/admin/article/manage").sessionAttr("userId", admin.getId())
						.requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("data-list-url=\"/api/article/list/all\"")));
		mockMvc.perform(get("/article/me").sessionAttr("userId", admin.getId())
						.requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("data-list-url=\"/api/article/list/me\"")));
		mockMvc.perform(get("/api/article/list/all").sessionAttr("userId", admin.getId()))
				.andExpect(jsonPath("$.data", hasSize(2)));
		mockMvc.perform(get("/api/article/list/me").sessionAttr("userId", admin.getId()))
				.andExpect(jsonPath("$.data", hasSize(1)))
				.andExpect(jsonPath("$.data[0].authorName").value("admin"));
	}

	@Test
	void publicArticlePagesRenderFormattedTimestampsInHtml() throws Exception {
		User author = createUser("author", false);
		Article article = new Article();
		article.setName("Published article");
		article.setAuthor(author);
		article.setHidden(false);
		article.setCreateTime(Instant.parse("2026-12-07T18:04:05Z"));
		article.setUpdateTime(Instant.parse("2026-12-08T07:21:22Z"));
		articleService.saveArticle(article);

		var csrf = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "test-token");
		var published = containsString("<time datetime=\"2026-12-07T18:04:05Z\">2026-12-08 02:04</time>");
		var updated = containsString("<time datetime=\"2026-12-08T07:21:22Z\">2026-12-08 15:21</time>");

		mockMvc.perform(get("/article/list").requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("aria-current=\"page\">1</a>")))
				.andExpect(content().string(published));
		mockMvc.perform(get("/article/view/{id}", article.getId()).requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(published))
				.andExpect(content().string(updated));
	}

	@Test
	void publicListRendersPagesAndPreservesQueryParametersInFragmentLinks() throws Exception {
		User author = createUser("paging-author", false);
		for (int i = 1; i <= 14; i++) {
			Article article = new Article();
			article.setName("Paging article " + i);
			article.setAuthor(author);
			article.setHidden(false);
			article.setCreateTime(Instant.ofEpochSecond(i));
			article.setUpdateTime(article.getCreateTime());
			articleService.saveArticle(article);
		}

		var csrf = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "test-token");
		mockMvc.perform(get("/article/list").queryParam("size", "1").queryParam("lang", "en")
						.queryParam("tag", "C++", "a&b").requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("<title>Article List</title>")))
				.andExpect(content().string(containsString("aria-current=\"page\">1</a>")))
				.andExpect(content().string(containsString(">Paging article 14</a>")))
				.andExpect(content().string(not(containsString(">Paging article 13</a>"))))
				.andExpect(content().string(not(containsString("rel=\"prev\""))))
				.andExpect(content().string(not(containsString("&amp;page=6\""))))
				.andExpect(content().string(containsString("href=\"?size=1&amp;lang=en&amp;tag=C%2B%2B&amp;tag=a%26b&amp;page=5\">6</a>")));

		mockMvc.perform(get("/article/list").queryParam("page", "7").queryParam("size", "1")
						.queryParam("lang", "en").header("X-Article-List-Fragment", "true"))
				.andExpect(status().isOk())
				.andExpect(header().stringValues("Vary", "X-Article-List-Fragment"))
				.andExpect(content().string(not(containsString("<title>"))))
				.andExpect(content().string(containsString("data-article-page")))
				.andExpect(content().string(containsString("aria-current=\"page\">8</a>")))
				.andExpect(content().string(containsString("href=\"?size=1&amp;lang=en&amp;page=2\">3</a>")))
				.andExpect(content().string(containsString("href=\"?size=1&amp;lang=en&amp;page=12\">13</a>")))
				.andExpect(content().string(not(containsString("&amp;page=1\""))))
				.andExpect(content().string(not(containsString("&amp;page=13\""))))
				.andExpect(content().string(containsString(">Paging article 7</a>")));

		mockMvc.perform(get("/article/list").queryParam("page", "13").queryParam("size", "1")
						.header("X-Article-List-Fragment", "true"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("aria-current=\"page\">14</a>")))
				.andExpect(content().string(not(containsString("rel=\"next\""))))
				.andExpect(content().string(containsString(">Paging article 1</a>")));
	}

	@Test
	void allArticlesRequireAnAdminSession() throws Exception {
		User author = createUser("author", false);
		mockMvc.perform(get("/admin/article/manage").sessionAttr("userId", author.getId()))
				.andExpect(redirectedUrl("/"));
		mockMvc.perform(get("/api/article/list/all").sessionAttr("userId", author.getId()))
				.andExpect(jsonPath("$.code").value("403 FORBIDDEN"))
				.andExpect(jsonPath("$.data").doesNotExist());
		mockMvc.perform(get("/api/article/list/all"))
				.andExpect(jsonPath("$.code").value("401 UNAUTHORIZED"));
	}

	private User createUser(String username, boolean admin) {
		User user = new User();
		user.setUsername(username);
		user.setUsernameNormalized(username);
		user.setPasswordHash("test-hash");
		user.setRegisterTime(Instant.now());
		user.setAdmin(admin);
		return userRepository.save(user);
	}
}
