package org.keroshi.keroshiblog.controller;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keroshi.keroshiblog.domain.InviteCode;
import org.keroshi.keroshiblog.domain.User;
import org.keroshi.keroshiblog.repository.InviteCodeRepository;
import org.keroshi.keroshiblog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:invite-management-test")
@Transactional
class InviteManagementTest {
	private static final String MANAGE_URL = "/admin/invite/manage";
	private static final String API_URL = "/admin/api/invites";

	@Autowired
	private WebApplicationContext context;
	@Autowired
	private UserService userService;
	@Autowired
	private InviteCodeRepository inviteCodes;

	private MockMvc mockMvc;
	private User admin;

	@BeforeEach
	void setUp() {
		mockMvc = webAppContextSetup(context)
				.addFilters(context.getBean("springSecurityFilterChain", Filter.class))
				.build();
		admin = userService.register("admin", "password123", null).data();
	}

	@Test
	void adminCanGenerateAnInviteAndSeeWhoUsedIt() throws Exception {
		var page = mockMvc.perform(get(MANAGE_URL).sessionAttr("userId", admin.getId()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("暂时还没有邀请码。")))
				.andExpect(content().string(containsString("data-api-url=\"" + API_URL + "\"")))
				.andReturn();
		var adminSession = (MockHttpSession) page.getRequest().getSession(false);
		mockMvc.perform(get(API_URL).session(adminSession))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data").isEmpty());
		var older = saveOlderInvite();

		mockMvc.perform(post(API_URL).session(adminSession).header("X-CSRF-TOKEN", csrfToken(page)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true));

		var invites = inviteCodes.findAllByOrderByCreateTimeDescCodeAsc();
		assertEquals(2, invites.size());
		String code = invites.getFirst().getCode();
		mockMvc.perform(get(API_URL).session(adminSession))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[0].code").value(matchesPattern("KERO-[A-Z2-9]{4}-[A-Z2-9]{4}")))
				.andExpect(jsonPath("$.data[0].code").value(code))
				.andExpect(jsonPath("$.data[0].used").value(false))
				.andExpect(jsonPath("$.data[1].code").value(older.getCode()));

		var registerPage = mockMvc.perform(get("/register")).andReturn();
		var guestSession = (MockHttpSession) registerPage.getRequest().getSession(false);
		mockMvc.perform(post("/api/register").session(guestSession).header("X-CSRF-TOKEN", csrfToken(registerPage))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"guestuser","password":"password123"}
								"""))
				.andExpect(jsonPath("$.code").value("INVITE_CODE_EMPTY"))
				.andExpect(jsonPath("$.message").value("请输入邀请码。"));
		mockMvc.perform(post("/api/register").session(guestSession).header("X-CSRF-TOKEN", csrfToken(registerPage))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"guestuser","password":"password123","inviteCode":"%s"}
								""".formatted(code)))
				.andExpect(jsonPath("$.success").value(true));

		mockMvc.perform(get(MANAGE_URL).session(adminSession).param("lang", "en"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Manage Invite Codes")))
				.andExpect(content().string(containsString("data-copy-invite")));
		mockMvc.perform(get(API_URL).session(adminSession))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[0].used").value(true))
				.andExpect(jsonPath("$.data[0].usedBy").value("guestuser"))
				.andExpect(jsonPath("$.data[0].usedTime").isNotEmpty());
	}

	@Test
	void inviteManagementRequiresAnAdminAndGenerationRequiresCsrf() throws Exception {
		mockMvc.perform(get(MANAGE_URL))
				.andExpect(redirectedUrl("/login?redirect=%2Fadmin%2Finvite%2Fmanage"));
		mockMvc.perform(get(API_URL))
				.andExpect(redirectedUrl("/login?redirect=%2Fadmin%2Fapi%2Finvites"));

		var member = userService.register("member", "password123", saveOlderInvite().getCode()).data();
		mockMvc.perform(get(MANAGE_URL).sessionAttr("userId", member.getId()))
				.andExpect(redirectedUrl("/"));
		mockMvc.perform(get(API_URL).sessionAttr("userId", member.getId()))
				.andExpect(redirectedUrl("/"));
		mockMvc.perform(post(API_URL).sessionAttr("userId", admin.getId()))
				.andExpect(status().isForbidden());

		var home = mockMvc.perform(get("/").sessionAttr("userId", member.getId()))
				.andExpect(status().isOk())
				.andReturn();
		var memberSession = (MockHttpSession) home.getRequest().getSession(false);
		mockMvc.perform(post(API_URL).session(memberSession).header("X-CSRF-TOKEN", csrfToken(home)))
				.andExpect(redirectedUrl("/"));
		assertEquals(1, inviteCodes.count());
	}

	private InviteCode saveOlderInvite() {
		var invite = new InviteCode();
		invite.setCode("KERO-ABCD-2345");
		invite.setCreateTime(Instant.EPOCH);
		return inviteCodes.save(invite);
	}

	private String csrfToken(MvcResult result) {
		return ((CsrfToken) result.getRequest().getAttribute("_csrf")).getToken();
	}
}
