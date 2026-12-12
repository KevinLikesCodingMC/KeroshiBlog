package org.keroshi.keroshiblog.controller;

import jakarta.servlet.http.HttpSession;
import org.keroshi.keroshiblog.dto.LoginRequest;
import org.keroshi.keroshiblog.dto.RegisterRequest;
import org.keroshi.keroshiblog.result.Result;
import org.keroshi.keroshiblog.service.UserService;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Locale;

@Controller
public class UserController {
	private final UserService userService;
	private final MessageSource messageSource;

	public UserController(UserService userService, MessageSource messageSource) {
		this.userService = userService;
		this.messageSource = messageSource;
	}

	@RequestMapping("/register")
	public String register(HttpSession session) {

		if (session.getAttribute("userId") != null) {
			return "redirect:/";
		}

		return "user/register";
	}

	@ResponseBody
	@PostMapping("/api/register")
	public AuthResponse registerApi(
			@RequestBody RegisterRequest request,
			Locale locale
	) {
		var result = userService.register(
				request.username(),
				request.password(),
				request.inviteCode()
		);

		return authResponse(result, locale);
	}

	@RequestMapping("/login")
	public String login(HttpSession session) {

		if (session.getAttribute("userId") != null) {
			return "redirect:/";
		}

		return "user/login";
	}

	@ResponseBody
	@PostMapping("/api/login")
	public AuthResponse loginApi(
			@RequestBody LoginRequest request,
			HttpSession session,
			Locale locale
	) {

		if (session.getAttribute("userId") != null) {
			return authResponse(Result.fail("ALREADY_LOGIN"), locale);
		}

		var result = userService.login(
			request.username(),
			request.password()
		);

		if (result.success()) {
			session.setAttribute("userId", result.data().getId());
		}
		return authResponse(result, locale);
	}

	@ResponseBody
	@PostMapping("/api/logout")
	public Result<Void> logoutApi(
		HttpSession session
	) {
		session.invalidate();
		return Result.ok();
	}

	private AuthResponse authResponse(Result<?> result, Locale locale) {
		if (result.success()) {
			return new AuthResponse(true, result.code(), null, null);
		}

		String key = "user.error." + result.code().toLowerCase(Locale.ROOT);
		String fallback = messageSource.getMessage("user.error.generic", null, locale);
		String message = messageSource.getMessage(key, null, fallback, locale);
		return new AuthResponse(false, result.code(), null, message);
	}

	public record AuthResponse(boolean success, String code, Void data, String message) {

	}
}
