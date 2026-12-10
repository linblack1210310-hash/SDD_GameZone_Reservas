package com.gamezone.reservas;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WorkerNotificationClient implements NotificationClient {

	private final RestClient restClient;

	private record WorkerNotificationResponse(boolean enviado) {
	}

	public WorkerNotificationClient(RestClient.Builder builder,
			@Value("${app.worker-url}") String workerUrl) {
		this.restClient = builder.baseUrl(workerUrl).build();
	}

	@Override
	public void sendConfirmation(ReservationDetails reservation) {
		send(WorkerNotificationRequest.confirmation(reservation));
	}

	@Override
	public void sendCancellation(ReservationDetails reservation) {
		send(WorkerNotificationRequest.cancellation(reservation));
	}

	private void send(WorkerNotificationRequest request) {
		try {
			WorkerNotificationResponse response = restClient.post()
					.uri("/notify")
					.contentType(MediaType.APPLICATION_JSON)
					.body(request)
					.retrieve()
					.body(WorkerNotificationResponse.class);
			if (response == null || !response.enviado()) {
				throw new NotificationException(
						"Notification Worker did not confirm Resend acceptance",
						new IllegalStateException("Missing enviado=true in Worker response"));
			}
		} catch (RestClientException exception) {
			throw new NotificationException("Notification Worker request failed", exception);
		}
	}
}
