package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class WorkerNotificationClientTest {

	@Test
	void postsConfirmationPayloadToConfiguredWorkerUrl() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		WorkerNotificationClient client = new WorkerNotificationClient(builder, "http://worker.test");
		server.expect(requestTo("http://worker.test/notify"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(content().json(contractExample("CONFIRMACION"), true))
				.andRespond(withSuccess("{\"enviado\":true}", MediaType.APPLICATION_JSON));

		client.sendConfirmation(details());

		server.verify();
	}

	@Test
	void postsCancellationPayloadToConfiguredWorkerUrl() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		WorkerNotificationClient client = new WorkerNotificationClient(builder, "http://worker.test");
		server.expect(requestTo("http://worker.test/notify"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(content().json(contractExample("CANCELACION"), true))
				.andRespond(withSuccess("{\"enviado\":true}", MediaType.APPLICATION_JSON));

		client.sendCancellation(details());

		server.verify();
	}

	@Test
	void wrapsWorkerErrorForReservationService() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		WorkerNotificationClient client = new WorkerNotificationClient(builder, "http://worker.test");
		server.expect(requestTo("http://worker.test/notify"))
				.andRespond(withServerError());

		assertThrows(NotificationException.class, () -> client.sendConfirmation(details()));

		server.verify();
	}

	@Test
	void rejectsSuccessfulHttpResponseWithoutExplicitResendAcceptance() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		WorkerNotificationClient client = new WorkerNotificationClient(builder, "http://worker.test");
		server.expect(requestTo("http://worker.test/notify"))
				.andRespond(withSuccess("{\"status\":\"ok\"}", MediaType.APPLICATION_JSON));

		assertThrows(NotificationException.class, () -> client.sendConfirmation(details()));

		server.verify();
	}

	@Test
	void rejectsEmptyWorkerSuccessResponse() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		WorkerNotificationClient client = new WorkerNotificationClient(builder, "http://worker.test");
		server.expect(requestTo("http://worker.test/notify"))
				.andRespond(withSuccess());

		assertThrows(NotificationException.class, () -> client.sendConfirmation(details()));

		server.verify();
	}

	private ReservationDetails details() {
		return new ReservationDetails(10L, 2L, "Sala PlayStation 5", "Juan", "jugador@example.com",
				LocalDate.of(2026, 12, 7), LocalTime.of(16, 0), LocalTime.of(18, 0));
	}

	private String contractExample(String notificationType) {
		Path directory = Path.of("").toAbsolutePath();
		while (directory != null) {
			Path contract = directory.resolve("contracts/worker-notify.json");
			if (Files.isRegularFile(contract)) {
				try {
					JsonNode examples = new ObjectMapper().readTree(contract.toFile()).path("examples");
					for (JsonNode example : examples) {
						if (notificationType.equals(example.path("tipo").asText())) {
							return example.toString();
						}
					}
				} catch (IOException exception) {
					throw new IllegalStateException("Unable to read worker notification contract", exception);
				}
				throw new IllegalStateException("Notification example not found: " + notificationType);
			}
			directory = directory.getParent();
		}
		throw new IllegalStateException("Unable to locate contracts/worker-notify.json");
	}
}
