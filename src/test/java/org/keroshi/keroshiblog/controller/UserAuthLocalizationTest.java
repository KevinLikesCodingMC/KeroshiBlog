package org.keroshi.keroshiblog.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:user-auth-localization-test")
@Transactional
class UserAuthLocalizationTest {
	@Autowired
	private WebApplicationContext context;

	@Test
	void registerTranslatesTheSameCodeUsingTheLocaleCookie() throws Exception {
		var mockMvc = webAppContextSetup(context).build();
		var registration = """
				{"username":"tester","password":"password123","inviteCode":""}
				""";

		var languageCookies = mockMvc.perform(post("/api/register").param("lang", "en")
						.contentType(MediaType.APPLICATION_JSON).content(registration))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.code").value("SUCCESS"))
				.andReturn().getResponse().getCookies();

		mockMvc.perform(post("/api/register").cookie(languageCookies)
						.contentType(MediaType.APPLICATION_JSON).content(registration))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("USERNAME_EXISTS"))
				.andExpect(jsonPath("$.message").value("This username is already taken."));

		mockMvc.perform(post("/api/register")
						.contentType(MediaType.APPLICATION_JSON).content(registration))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("USERNAME_EXISTS"))
				.andExpect(jsonPath("$.message").value("这个用户名已被使用。"));
	}

	@Test
	void loginTranslatesAnErrorWithTheSelectedLocale() throws Exception {
		var mockMvc = webAppContextSetup(context).build();
		mockMvc.perform(post("/api/login").param("lang", "en")
						.contentType(MediaType.APPLICATION_JSON).content("""
								{"username":"","password":"password123"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("USERNAME_EMPTY"))
				.andExpect(jsonPath("$.message").value("Enter your username."));
	}
}
