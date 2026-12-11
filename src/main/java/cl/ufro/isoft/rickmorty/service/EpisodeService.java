package cl.ufro.isoft.rickmorty.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class EpisodeService {

    private static final Duration CACHE_DURATION = Duration.ofMinutes(1);

    private final RestClient client = RestClient.create("https://rickandmortyapi.com/api");
    private final ConcurrentMap<String, CachedSeason> cache = new ConcurrentHashMap<>();

    public List<SeasonEpisode> getEpisodesBySeason(String season) {
        CachedSeason cached = cache.compute(season, (key, current) -> {
            if (current != null && Instant.now().isBefore(current.expiresAt())) {
                return current;
            }

            List<SeasonEpisode> episodes = fetchEpisodesBySeason(key);
            return new CachedSeason(List.copyOf(episodes), Instant.now().plus(CACHE_DURATION));
        });
        return cached.episodes();
    }

    private List<SeasonEpisode> fetchEpisodesBySeason(String season) {
        String seasonCode = "S0" + season;
        List<SeasonEpisode> episodes = new ArrayList<>();
        int pageNumber = 1;
        EpisodePage page;

        do {
            page = client.get()
                    .uri("/episode?episode={seasonCode}&page={pageNumber}", seasonCode, pageNumber)
                    .retrieve()
                    .body(EpisodePage.class);

            for (ApiEpisode episode : page.results()) {
                episodes.add(new SeasonEpisode(
                        episode.episode(), episode.name(), episode.airDate(), episode.characters().size()));
            }

            pageNumber++;
        } while (pageNumber <= page.info().pages());

        return episodes;
    }

    private record CachedSeason(List<SeasonEpisode> episodes, Instant expiresAt) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record EpisodePage(PageInfo info, List<ApiEpisode> results) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record PageInfo(int pages) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ApiEpisode(
            String episode,
            String name,
            @JsonProperty("air_date") String airDate,
            List<String> characters) {}

    public record SeasonEpisode(
            String codigo,
            String nombre,
            @JsonProperty("fecha_emision") String fechaEmision,
            @JsonProperty("total_personajes") int totalPersonajes) {}
}
