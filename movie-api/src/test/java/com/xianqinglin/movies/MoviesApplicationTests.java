package com.xianqinglin.movies;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.core.env.Environment;

@SpringBootTest
@ActiveProfiles("test")
class MoviesApplicationTests {
	@Autowired
	Environment env;

	@Test
	void contextLoads() {
		assertThat(env.getActiveProfiles()).contains("test");
	}
}
