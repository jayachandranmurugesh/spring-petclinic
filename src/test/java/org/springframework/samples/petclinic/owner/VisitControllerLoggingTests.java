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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Logging integration tests for {@link VisitController}
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class VisitControllerLoggingTests {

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
	void visitBooking_LogsInfoEvent() {
		listAppender.list.clear();

		// Book a visit for owner 1, pet 1 with a future date
		LocalDate futureDate = LocalDate.now().plusDays(1);
		ResponseEntity<String> response = restTemplate.postForEntity(
			"http://localhost:" + port + "/owners/1/pets/1/visits/new",
			"date=" + futureDate + "&description=Checkup",
			String.class);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("INFO") &&
				event.getFormattedMessage().contains("Visit booked:")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected INFO log 'Visit booked:' not found");
	}

	@Test
	void visitPastDate_LogsWarnEvent() {
		listAppender.list.clear();

		// Try to book a visit with a past date
		LocalDate pastDate = LocalDate.now().minusDays(1);
		ResponseEntity<String> response = restTemplate.postForEntity(
			"http://localhost:" + port + "/owners/1/pets/1/visits/new",
			"date=" + pastDate + "&description=Checkup",
			String.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());

		boolean found = false;
		for (ILoggingEvent event : listAppender.list) {
			if (event.getLevel().toString().equals("WARN") &&
				event.getFormattedMessage().contains("Visit date") &&
				event.getFormattedMessage().contains("not in the future")) {
				found = true;
				break;
			}
		}
		assertTrue(found, "Expected WARN log about visit date not in future not found");
	}
}
