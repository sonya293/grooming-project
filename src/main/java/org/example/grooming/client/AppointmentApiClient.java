package org.example.grooming.client;

import org.example.grooming.model.AppointmentModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/appointments) через RestClient. */
@Component
public class AppointmentApiClient {

    private final RestClient restClient;

    public AppointmentApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<AppointmentModel> getAll() {
        return restClient.get()
                .uri("/api/appointments")
                .retrieve()
                .body(new ParameterizedTypeReference<List<AppointmentModel>>() {});
    }

    public List<AppointmentModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            AppointmentModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/appointments?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<AppointmentModel>>() {});
        }
        return getAll();
    }

    public AppointmentModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/appointments/{id}", id)
                    .retrieve()
                    .body(AppointmentModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public AppointmentModel create(AppointmentModel item) {
        return restClient.post()
                .uri("/api/appointments")
                .body(item)
                .retrieve()
                .body(AppointmentModel.class);
    }

    public AppointmentModel update(Integer id, AppointmentModel item) {
        return restClient.put()
                .uri("/api/appointments/{id}", id)
                .body(item)
                .retrieve()
                .body(AppointmentModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/appointments/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
