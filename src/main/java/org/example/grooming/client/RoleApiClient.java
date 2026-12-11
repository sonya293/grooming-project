package org.example.grooming.client;

import org.example.grooming.model.RoleModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/roles) через RestClient. */
@Component
public class RoleApiClient {

    private final RestClient restClient;

    public RoleApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<RoleModel> getAll() {
        return restClient.get()
                .uri("/api/roles")
                .retrieve()
                .body(new ParameterizedTypeReference<List<RoleModel>>() {});
    }

    public List<RoleModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            RoleModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/roles?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<RoleModel>>() {});
        }
        return getAll();
    }

    public RoleModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/roles/{id}", id)
                    .retrieve()
                    .body(RoleModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public RoleModel create(RoleModel item) {
        return restClient.post()
                .uri("/api/roles")
                .body(item)
                .retrieve()
                .body(RoleModel.class);
    }

    public RoleModel update(Integer id, RoleModel item) {
        return restClient.put()
                .uri("/api/roles/{id}", id)
                .body(item)
                .retrieve()
                .body(RoleModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/roles/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
