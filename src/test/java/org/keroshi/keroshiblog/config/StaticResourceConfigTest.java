package org.keroshi.keroshiblog.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {
		"app.data-dir=build/test-data/custom-css",
		"spring.datasource.url=jdbc:h2:mem:static-resource-test"
})
class StaticResourceConfigTest {
	private static final Path DATA_DIRECTORY = Path.of(
			"build/test-data/custom-css"
	).toAbsolutePath();
	private static final Path ASSET_DIRECTORY = DATA_DIRECTORY.resolve("assets");
	private static final String CUSTOM_CSS = ".navbar { color: rebeccapurple; }";

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeAll
	static void createCustomStylesheet() throws IOException {
		Files.createDirectories(ASSET_DIRECTORY);
		Files.writeString(ASSET_DIRECTORY.resolve("custom.css"), CUSTOM_CSS);
	}

	@AfterAll
	static void removeCustomStylesheet() throws IOException {
		Files.deleteIfExists(ASSET_DIRECTORY.resolve("custom.css"));
		Files.deleteIfExists(ASSET_DIRECTORY);
		Files.deleteIfExists(DATA_DIRECTORY);
	}

	@BeforeEach
	void setUp() {
		mockMvc = webAppContextSetup(context).build();
	}

	@Test
	void servesCustomStylesheetFromDataDirectory() throws Exception {
		mockMvc.perform(get("/assets/custom.css"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("text/css")))
				.andExpect(content().string(CUSTOM_CSS));
	}
}
