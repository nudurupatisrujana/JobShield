package com.jobshield.analysis;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class JobAnalysisControllerTests {

	@Autowired
	private WebApplicationContext webApplicationContext;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
	}

	@Test
	void servesTheJobShieldHomepage() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(forwardedUrl("index.html"));

		mockMvc.perform(get("/index.html"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("JobShield AI")));
	}

	@Test
	void analyzesJobDescriptionThroughTheApi() throws Exception {
		mockMvc.perform(post("/api/analyze")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"description\":\"Applicants must pay a registration fee before interviews.\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.riskScore").value(35))
				.andExpect(jsonPath("$.indicators[0].title").value("Registration or application fee"))
				.andExpect(jsonPath("$.notice").value(
						"This score reflects warning signs only. It is not proof that a job is fraudulent."));
	}
}
