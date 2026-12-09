package org.keroshi.keroshiblog.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.keroshi.keroshiblog.domain.Article;
import org.keroshi.keroshiblog.domain.User;
import org.keroshi.keroshiblog.dto.ArticleResponse;
import org.keroshi.keroshiblog.service.ArticleService;
import org.keroshi.keroshiblog.service.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import java.util.StringJoiner;


@Controller
public class ArticleController {
	private static final String ARTICLE_LIST_FRAGMENT_HEADER = "X-Article-List-Fragment";
	private static final int PAGE_LINK_RADIUS = 5;

	private final ArticleService articleService;
	private final UserService userService;
	public ArticleController(
			ArticleService articleService,
			UserService userService
	) {
		this.articleService = articleService;
		this.userService = userService;
	}

	@GetMapping("/article/list")
	public String articleList(
			@PageableDefault(size = 10) Pageable pageable,
			@RequestParam MultiValueMap<String, String> query,
			@RequestHeader(value = ARTICLE_LIST_FRAGMENT_HEADER, defaultValue = "false") String fragment,
			HttpServletResponse response,
			Model model
	) {
		int size = pageable.getPageSize();
		int number = Math.min(pageable.getPageNumber(), Integer.MAX_VALUE / size);
		var page = articleService.getPublishedArticles(PageRequest.of(number, size));
		int lastPage = Math.max(0, page.getTotalPages() - 1);
		if (number > lastPage) {
			page = articleService.getPublishedArticles(PageRequest.of(lastPage, size));
		}

		model.addAttribute("articlePage", page.map(ArticleResponse::from));
		model.addAttribute("startPage", Math.max(0, page.getNumber() - PAGE_LINK_RADIUS));
		model.addAttribute("endPage", Math.min(page.getTotalPages() - 1, (long) page.getNumber() + PAGE_LINK_RADIUS));
		model.addAttribute("pageUrlPrefix", pageUrlPrefix(query));

		response.addHeader(HttpHeaders.VARY, ARTICLE_LIST_FRAGMENT_HEADER);
		return "true".equals(fragment) ? "article/list :: article-page" : "article/list";
	}

	private String pageUrlPrefix(MultiValueMap<String, String> query) {
		var params = new StringJoiner("&", "?", "");
		query.forEach((name, values) -> {
			if (!"page".equals(name)) {
				String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);
				for (String value : values) {
					params.add(encodedName + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8));
				}
			}
		});
		return params.add("page=").toString();
	}

	@GetMapping("/article/me")
	public String myArticles(HttpSession session) {
		if (userService.getUser(session).isEmpty()) {
			return "redirect:/login";
		}

		return "article/me";
	}

	@RequestMapping("/article/edit/{id}")
	public String articleEdit(
			@PathVariable(value = "id") Long id,
			HttpSession session,
			Model model
	) {
		Optional<User> userOptional = userService.getUser(session);
		if (userOptional.isEmpty()) {
			return "redirect:/login";
		}

		Optional<Article> articleOptional = articleService.getArticleById(id);
		if (articleOptional.isEmpty()) {
			return "redirect:/";
		}

		User user = userOptional.get();
		Article article = articleOptional.get();

		if (! user.isAdmin() &&
				! Objects.equals(article.getAuthor().getId(), user.getId())) {
			return "redirect:/";
		}

		var response = ArticleResponse.from(article);

		model.addAttribute("article", response);
		model.addAttribute("admin", user.isAdmin());

		return "article/edit";
	}

	@RequestMapping("/article/view/{id}")
	public String articleView(
			@PathVariable(value = "id") Long id,
			HttpSession session,
			Model model
	) {
		Optional<Article> articleOptional = articleService.getArticleById(id);
		if (articleOptional.isEmpty()) {
			return "redirect:/";
		}

		Article article = articleOptional.get();

		if (article.isHidden()) {
			Optional<User> userOptional = userService.getUser(session);
			if (userOptional.isEmpty()) {
				return "redirect:/";
			}

			User user = userOptional.get();
			if (! user.isAdmin() &&
					! Objects.equals(article.getAuthor().getId(), user.getId())) {
				return "redirect:/";
			}
		}

		var response = ArticleResponse.from(article);
		model.addAttribute("article", response);

		return "article/view";
	}

}
