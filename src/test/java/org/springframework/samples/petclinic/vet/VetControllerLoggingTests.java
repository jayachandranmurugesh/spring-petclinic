/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.vet;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Logging integration tests for {@link VetController}
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class VetControllerLoggingTests {

	@LocalServerPort
	int port;

	@Autowired
	private TestRestTemplate restTemplate;

	private ListAppender<ILoggingEvent> listAppender;

	@BeforeEach
	void setup() {
		Logger logger = (Logger) LoggerFactory.getLogger("org.springframework.samples.petclinic.vet");
		listAppender = new ListAppender<>();
		listAppender.start();
		logger.addAppender(listAppender);
	}

	@AfterEach
	void teardown() {
		Logger logger = (Logger) LoggerFactory.getLogger("org.springframework.samples.petclinic.vet");
		logger.detachAppender(listAppender);
	}

	@Test
	void vetList_LogsDebugEvent() {
		listAppender.list.clear();

		ResponseEntity<String> response = restTemplate.getForEntity(
			"http://localhost:" + port + "/vets.html",
			String.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("DEBUG") &&
				event.getFormattedMessage().contains("Listing vets:")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected DEBUG log 'Listing vets:' not found");
	}

	@Test
	void vetListJson_LogsDebugEvent() {
		listAppender.list.clear();

		ResponseEntity<String> response = restTemplate.getForEntity(
			"http://localhost:" + port + "/vets",
			String.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("DEBUG") &&
				event.getFormattedMessage().contains("Returning vet list as JSON:")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected DEBUG log 'Returning vet list as JSON:' not found");
	}
}
