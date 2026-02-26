package com.example.CRUD;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@SpringBootTest
@Import(CrudApplicationTests.MailTestConfig.class)
class CrudApplicationTests {

	@Test
	void contextLoads() {
	}

	@TestConfiguration
	static class MailTestConfig {
		@Bean
		JavaMailSender mailSender() {
			return new JavaMailSenderImpl();
		}
	}

}
