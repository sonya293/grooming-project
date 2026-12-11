package org.example.grooming.client;

import org.example.grooming.model.UserModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/users) через RestClient. */
@Component
public class UserApiClient {

    private final RestClient restClient;

    public UserApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<UserModel> getAll() {
        return restClient.get()
                .uri("/api/users")
                .retrieve()
                .body(new ParameterizedTypeReference<List<UserModel>>() {});
    }

    public List<UserModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            UserModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/users?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<UserModel>>() {});
        }
        return getAll();
    }

    public UserModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/users/{id}", id)
                    .retrieve()
                    .body(UserModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public UserModel create(UserModel item) {
        return restClient.post()
                .uri("/api/users")
                .body(item)
                .retrieve()
                .body(UserModel.class);
    }

    public UserModel update(Integer id, UserModel item) {
        return restClient.put()
                .uri("/api/users/{id}", id)
                .body(item)
                .retrieve()
                .body(UserModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/users/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }

    // найти пользователя по логину (нужно, чтобы узнать, кто сейчас вошёл)
    public UserModel getByUsername(String username) {
        return getAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
}
