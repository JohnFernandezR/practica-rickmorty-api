package cl.ufro.isoft.rickmorty.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class SpeciesDominanceService {

    private static final Duration CACHE_DURATION = Duration.ofMinutes(1);
    private static final long REQUEST_INTERVAL_NANOS = TimeUnit.MILLISECONDS.toNanos(500);
    private static final Comparator<ApiCharacter> DOMINANCE_ORDER = Comparator
            .comparingInt(ApiCharacter::episodeCount).reversed()
            .thenComparingInt(ApiCharacter::id);

    private final RestClient client = RestClient.create("https://rickandmortyapi.com/api");
    private final ConcurrentMap<String, CachedDominance> cache = new ConcurrentHashMap<>();
    private long lastRequestNanos = System.nanoTime() - REQUEST_INTERVAL_NANOS;

    public SpeciesDominance getSpeciesDominance(String species) {
        String cacheKey = species.toLowerCase(Locale.ROOT);
        CachedDominance cached = cache.compute(cacheKey, (key, current) -> {
            if (current != null && Instant.now().isBefore(current.expiresAt())) {
                return current;
            }

            SpeciesDominance result = fetchDominance(species);
            if (result == null) {
                return null;
            }
            return new CachedDominance(result, Instant.now().plus(CACHE_DURATION));
        });

        return cached == null ? new SpeciesDominance(species, 0, null) : cached.result();
    }

    private SpeciesDominance fetchDominance(String species) {
        CharacterPage page;
        try {
            page = fetchPage(species, 1);
        } catch (HttpClientErrorException.NotFound exception) {
            return null;
        }

        int total = 0;
        ApiCharacter winner = null;
        int pageCount = page.info().pages();

        for (int pageNumber = 1; pageNumber <= pageCount; pageNumber++) {
            if (pageNumber > 1) {
                page = fetchPage(species, pageNumber);
            }

            for (ApiCharacter character : page.results()) {
                if (!species.equalsIgnoreCase(character.species())) {
                    continue;
                }

                total++;
                if (winner == null || DOMINANCE_ORDER.compare(character, winner) < 0) {
                    winner = character;
                }
            }
        }

        if (winner == null) {
            return null;
        }

        return new SpeciesDominance(winner.species(), total,
                new FrequentCharacter(winner.id(), winner.name(), winner.episodeCount()));
    }

    private synchronized CharacterPage fetchPage(String species, int pageNumber) {
        long remaining = REQUEST_INTERVAL_NANOS - (System.nanoTime() - lastRequestNanos);
        if (remaining > 0) {
            try {
                TimeUnit.NANOSECONDS.sleep(remaining);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Se interrumpió la consulta de personajes.", exception);
            }
        }

        lastRequestNanos = System.nanoTime();
        return client.get()
                .uri("/character/?page={pageNumber}&species={species}", pageNumber, species)
                .retrieve()
                .body(CharacterPage.class);
    }

    private record CachedDominance(SpeciesDominance result, Instant expiresAt) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record CharacterPage(PageInfo info, List<ApiCharacter> results) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record PageInfo(int pages) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ApiCharacter(int id, String name, String species, List<String> episode) {

        int episodeCount() {
            return episode.size();
        }
    }

    public record SpeciesDominance(
            String especie,
            @JsonProperty("total_personajes") int totalPersonajes,
            @JsonProperty("personaje_mas_frecuente") FrequentCharacter personajeMasFrecuente) {}

    public record FrequentCharacter(int id, String nombre, int episodios) {}
}
