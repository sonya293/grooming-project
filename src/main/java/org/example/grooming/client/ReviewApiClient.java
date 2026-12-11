package org.example.grooming.client;

import org.example.grooming.model.ReviewModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/reviews) через RestClient. */
@Component
public class ReviewApiClient {

    private final RestClient restClient;

    public ReviewApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<ReviewModel> getAll() {
        return restClient.get()
                .uri("/api/reviews")
                .retrieve()
                .body(new ParameterizedTypeReference<List<ReviewModel>>() {});
    }

    public List<ReviewModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            ReviewModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/reviews?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ReviewModel>>() {});
        }
        return getAll();
    }

    public ReviewModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/reviews/{id}", id)
                    .retrieve()
                    .body(ReviewModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public ReviewModel create(ReviewModel item) {
        return restClient.post()
                .uri("/api/reviews")
                .body(item)
                .retrieve()
                .body(ReviewModel.class);
    }

    public ReviewModel update(Integer id, ReviewModel item) {
        return restClient.put()
                .uri("/api/reviews/{id}", id)
                .body(item)
                .retrieve()
                .body(ReviewModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/reviews/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
