package org.keroshi.keroshiblog.controller.advice;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class ThemeAdvice {
	private static final List<Theme> THEMES = List.of(
			new Theme("bootstrap5", "Bootstrap 5"),
			new Theme("bootstrap6", "Bootstrap 6 Alpha 2"),
			new Theme("bluearchive", "Blue Archive")
	);

	public record Theme(String id, String name) {}

	@ModelAttribute("themes")
	public List<Theme> themes() {
		return THEMES;
	}

	@ModelAttribute("currentTheme")
	public Theme currentTheme(@CookieValue(name = "theme", defaultValue = "") String id) {
		return THEMES.stream()
				.filter(theme -> theme.id().equals(id))
				.findFirst()
				.orElse(THEMES.getFirst());
	}
}
