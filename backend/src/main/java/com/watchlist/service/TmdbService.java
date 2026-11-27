package com.watchlist.service;

import com.watchlist.dto.TmdbDetails;
import com.watchlist.dto.TmdbResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TmdbService {

    private final RestClient restClient;
    private final String apiKey;

    public TmdbService(@Value("${tmdb.base-url}") String baseUrl,
                        @Value("${tmdb.api-key}") String apiKey) {
        this.restClient = RestClient.create(baseUrl);
        this.apiKey = apiKey;
    }

    public List<TmdbResult> search(String query, String category) {
        requireApiKey();

        if (category == null || category.isBlank()) {
            List<TmdbResult> combined = new ArrayList<>(searchByType(query, false));
            combined.addAll(searchByType(query, true));
            return combined;
        }

        return searchByType(query, isSeries(category));
    }

    @SuppressWarnings("unchecked")
    private List<TmdbResult> searchByType(String query, boolean isTv) {
        String path = isTv ? "/search/tv" : "/search/movie";

        Map<String, Object> response = restClient.get()
                .uri(uriBuilder -> uriBuilder.path(path)
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "de-DE")
                        .queryParam("query", query)
                        .build())
                .retrieve()
                .body(Map.class);

        List<Map<String, Object>> results = response == null
                ? List.of()
                : (List<Map<String, Object>>) response.getOrDefault("results", List.of());

        return results.stream()
                .limit(10)
                .map(r -> new TmdbResult(
                        ((Number) r.get("id")).longValue(),
                        (String) (isTv ? r.get("name") : r.get("title")),
                        (String) (isTv ? r.get("first_air_date") : r.get("release_date")),
                        isTv ? "Serie" : "Film"
                ))
                .toList();
    }

    @SuppressWarnings("unchecked")
    public TmdbDetails fetchDetails(Long tmdbId, String category) {
        requireApiKey();
        boolean isTv = isSeries(category);
        String path = isTv ? "/tv/" + tmdbId : "/movie/" + tmdbId;

        Map<String, Object> details = restClient.get()
                .uri(uriBuilder -> uriBuilder.path(path)
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "de-DE")
                        .build())
                .retrieve()
                .body(Map.class);

        if (details == null) {
            return new TmdbDetails(null, null);
        }

        if (isTv) {
            Number seasons = (Number) details.get("number_of_seasons");
            return new TmdbDetails(null, seasons != null ? seasons.intValue() : null);
        }

        Number runtime = (Number) details.get("runtime");
        return new TmdbDetails(runtime != null ? runtime.intValue() : null, null);
    }

    private boolean isSeries(String category) {
        return "Serie".equalsIgnoreCase(category) || "series".equalsIgnoreCase(category);
    }

    private void requireApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("TMDB_API_KEY ist nicht konfiguriert");
        }
    }
}
