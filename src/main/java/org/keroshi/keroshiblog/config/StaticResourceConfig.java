package org.keroshi.keroshiblog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {
	private final String dataDirectoryLocation;

	public StaticResourceConfig(@Value("${app.data-dir}") String dataDirectory) {
		String location = Path.of(dataDirectory)
				.resolve("assets")
				.toAbsolutePath()
				.normalize()
				.toUri()
				.toString();

		this.dataDirectoryLocation = location.endsWith("/")
				? location
				: location + "/";
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/assets/**")
				.addResourceLocations(dataDirectoryLocation);
	}
}
