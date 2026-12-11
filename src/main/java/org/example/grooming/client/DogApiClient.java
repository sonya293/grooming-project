package org.example.grooming.client;

import org.example.grooming.model.DogModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/dogs) через RestClient. */
@Component
public class DogApiClient {

    private final RestClient restClient;

    public DogApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<DogModel> getAll() {
        return restClient.get()
                .uri("/api/dogs")
                .retrieve()
                .body(new ParameterizedTypeReference<List<DogModel>>() {});
    }

    public List<DogModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            DogModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/dogs?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DogModel>>() {});
        }
        return getAll();
    }

    public DogModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/dogs/{id}", id)
                    .retrieve()
                    .body(DogModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public DogModel create(DogModel item) {
        return restClient.post()
                .uri("/api/dogs")
                .body(item)
                .retrieve()
                .body(DogModel.class);
    }

    public DogModel update(Integer id, DogModel item) {
        return restClient.put()
                .uri("/api/dogs/{id}", id)
                .body(item)
                .retrieve()
                .body(DogModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/dogs/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
