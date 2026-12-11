package cl.ufro.isoft.rickmorty.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

import cl.ufro.isoft.rickmorty.service.EpisodeService;

@RestController
public class EpisodeController {

    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService) {
        this.episodeService = episodeService;
    }

    @GetMapping("/episodes/season/{season}")
    public ResponseEntity<?> getEpisodesBySeason(@PathVariable("season") String season) {
        if (!season.matches("[1-5]")) {
            String error = "Temporada '%s' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5".formatted(season);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", error));
        }

        return ResponseEntity.ok(episodeService.getEpisodesBySeason(season));
    }

    @ExceptionHandler(HttpClientErrorException.TooManyRequests.class)
    public ResponseEntity<Map<String, String>> handleRateLimit(HttpClientErrorException.TooManyRequests exception) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE);
        HttpHeaders upstreamHeaders = exception.getResponseHeaders();
        String retryAfter = upstreamHeaders == null ? null : upstreamHeaders.getFirst(HttpHeaders.RETRY_AFTER);
        if (retryAfter != null) {
            response.header(HttpHeaders.RETRY_AFTER, retryAfter);
        }

        return response.body(Map.of("error", "La Rick and Morty API limitó temporalmente las solicitudes."));
    }
}
