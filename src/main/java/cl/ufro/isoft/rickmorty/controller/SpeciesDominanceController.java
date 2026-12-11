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

import cl.ufro.isoft.rickmorty.service.SpeciesDominanceService;
import cl.ufro.isoft.rickmorty.service.SpeciesDominanceService.SpeciesDominance;

@RestController
public class SpeciesDominanceController {

    private final SpeciesDominanceService service;

    public SpeciesDominanceController(SpeciesDominanceService service) {
        this.service = service;
    }

    @GetMapping("/characters/species-dominance/{species}")
    public SpeciesDominance getSpeciesDominance(@PathVariable("species") String species) {
        return service.getSpeciesDominance(species);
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
