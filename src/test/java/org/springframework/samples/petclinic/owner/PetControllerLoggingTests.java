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

package org.springframework.samples.petclinic.owner;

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
 * Logging integration tests for {@link PetController}
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class PetControllerLoggingTests {

	@LocalServerPort
	int port;

	@Autowired
	private TestRestTemplate restTemplate;

	private ListAppender<ILoggingEvent> listAppender;

	@BeforeEach
	void setup() {
		Logger logger = (Logger) LoggerFactory.getLogger("org.springframework.samples.petclinic.owner");
		listAppender = new ListAppender<>();
		listAppender.start();
		logger.addAppender(listAppender);
	}

	@AfterEach
	void teardown() {
		Logger logger = (Logger) LoggerFactory.getLogger("org.springframework.samples.petclinic.owner");
		logger.detachAppender(listAppender);
	}

	@Test
	void petCreation_LogsInfoEvent() {
		listAppender.list.clear();

		// Create a pet for owner with id 1 (George Franklin)
		ResponseEntity<String> response = restTemplate.postForEntity(
			"http://localhost:" + port + "/owners/1/pets/new",
			"name=Fluffy&type=1&birthDate=2020-01-01",
			String.class);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("INFO") &&
				event.getFormattedMessage().matches("Pet added:.*")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected INFO log 'Pet added:' not found");
	}

	@Test
	void duplicatePetName_LogsWarnEvent() {
		listAppender.list.clear();

		// Try to create a pet with duplicate name (Max already exists for owner 1)
		ResponseEntity<String> response = restTemplate.postForEntity(
			"http://localhost:" + port + "/owners/1/pets/new",
			"name=Max&type=1&birthDate=2020-01-01",
			String.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("WARN") &&
				event.getFormattedMessage().contains("Duplicate pet name")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected WARN log 'Duplicate pet name' not found");
	}

	@Test
	void futureBirthDate_LogsWarnEvent() {
		listAppender.list.clear();

		// Try to create a pet with future birth date
		ResponseEntity<String> response = restTemplate.postForEntity(
			"http://localhost:" + port + "/owners/1/pets/new",
			"name=Spot&type=1&birthDate=2099-01-01",
			String.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("WARN") &&
				event.getFormattedMessage().contains("Pet birth date") &&
				event.getFormattedMessage().contains("future")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected WARN log about future birth date not found");
	}
}
