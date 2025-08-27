package com.example.ollamaexample;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class OllamaexampleApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void testAskEndpoint() throws Exception {
		String sampleQuestion = "What is Java?";

		mockMvc.perform(get("/ask")
						.contentType(MediaType.APPLICATION_JSON)
						.content(sampleQuestion))
				.andExpect(status().isOk())  // Expect HTTP 200
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Java"))); // Expect Java in response
	}
}
