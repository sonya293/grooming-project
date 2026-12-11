package org.example.grooming.client;

import org.example.grooming.model.GroomerModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/groomers) через RestClient. */
@Component
public class GroomerApiClient {

    private final RestClient restClient;

    public GroomerApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<GroomerModel> getAll() {
        return restClient.get()
                .uri("/api/groomers")
                .retrieve()
                .body(new ParameterizedTypeReference<List<GroomerModel>>() {});
    }

    public List<GroomerModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            GroomerModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/groomers?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GroomerModel>>() {});
        }
        return getAll();
    }

    public GroomerModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/groomers/{id}", id)
                    .retrieve()
                    .body(GroomerModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public GroomerModel create(GroomerModel item) {
        return restClient.post()
                .uri("/api/groomers")
                .body(item)
                .retrieve()
                .body(GroomerModel.class);
    }

    public GroomerModel update(Integer id, GroomerModel item) {
        return restClient.put()
                .uri("/api/groomers/{id}", id)
                .body(item)
                .retrieve()
                .body(GroomerModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/groomers/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
