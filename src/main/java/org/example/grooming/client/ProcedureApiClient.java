package org.example.grooming.client;

import org.example.grooming.model.ProcedureModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Клиент: ходит в наш же REST API (/api/procedures) через RestClient. */
@Component
public class ProcedureApiClient {

    private final RestClient restClient;

    public ProcedureApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<ProcedureModel> getAll() {
        return restClient.get()
                .uri("/api/procedures")
                .retrieve()
                .body(new ParameterizedTypeReference<List<ProcedureModel>>() {});
    }

    public List<ProcedureModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            ProcedureModel one = getById(searchId);
            return one == null ? List.of() : List.of(one);
        }
        if (searchText != null && !searchText.isBlank()) {
            return restClient.get()
                    .uri("/api/procedures?searchText={text}", searchText)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ProcedureModel>>() {});
        }
        return getAll();
    }

    public ProcedureModel getById(Integer id) {
        try {
            return restClient.get()
                    .uri("/api/procedures/{id}", id)
                    .retrieve()
                    .body(ProcedureModel.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;   // 404 -> просто нет такой записи
        }
    }

    public ProcedureModel create(ProcedureModel item) {
        return restClient.post()
                .uri("/api/procedures")
                .body(item)
                .retrieve()
                .body(ProcedureModel.class);
    }

    public ProcedureModel update(Integer id, ProcedureModel item) {
        return restClient.put()
                .uri("/api/procedures/{id}", id)
                .body(item)
                .retrieve()
                .body(ProcedureModel.class);
    }

    public void delete(Integer id) {
        restClient.delete()
                .uri("/api/procedures/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
