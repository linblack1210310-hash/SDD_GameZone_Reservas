package com.gamezone.reservas;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WorkerNotificationClient implements NotificationClient {

	private final RestClient restClient;

	public WorkerNotificationClient(RestClient.Builder builder,
			@Value("${app.worker-url}") String workerUrl) {
		this.restClient = builder.baseUrl(workerUrl).build();
	}

	@Override
	public void sendConfirmation(ReservationDetails reservation) {
		try {
			restClient.post()
					.uri("/notify")
					.contentType(MediaType.APPLICATION_JSON)
					.body(WorkerNotificationRequest.confirmation(reservation))
					.retrieve()
					.toBodilessEntity();
		} catch (RestClientException exception) {
			throw new NotificationException("Notification Worker request failed", exception);
		}
	}
}
