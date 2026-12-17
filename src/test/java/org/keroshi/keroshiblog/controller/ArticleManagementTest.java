package org.keroshi.keroshiblog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
	void onlyAuthorAndAdminSeeEditLinkOnPublicArticle() throws Exception {
		User author = createUser("author", false);
		User admin = createUser("admin", true);
		User reader = createUser("reader", false);
		articleService.createArticle(author);
		var article = articleService.getAllArticles().getFirst();
		article.setHidden(false);

		var csrf = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "test-token");
		String url = "/article/view/" + article.getId();
		var link = containsString("href=\"/article/edit/" + article.getId() + "\"");
		for (User user : new User[]{author, admin}) {
			mockMvc.perform(get(url).sessionAttr("userId", user.getId()).requestAttr("_csrf", csrf))
					.andExpect(status().isOk())
					.andExpect(content().string(link));
		}
		mockMvc.perform(get(url).sessionAttr("userId", reader.getId()).requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(not(link)));
		mockMvc.perform(get(url).requestAttr("_csrf", csrf))
				.andExpect(status().isOk())
				.andExpect(content().string(not(link)));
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
