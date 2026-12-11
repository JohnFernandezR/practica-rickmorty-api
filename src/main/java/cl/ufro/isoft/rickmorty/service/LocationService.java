package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.dto.LocationCensusDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LocationService {

    private final RestClient restClient;

    public LocationService() {
        this.restClient = RestClient.create("https://rickandmortyapi.com/api");
    }

    @SuppressWarnings("rawtypes")
    public LocationCensusDTO getLocationCensus(int id) {
        Map locationData;
        try {
            locationData = restClient.get()
                    .uri("/location/" + id)
                    .retrieve()
                    .body(Map.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }

        if (locationData == null) {
            return null;
        }

        int locId = ((Number) locationData.get("id")).intValue();
        String nombre = (String) locationData.get("name");
        String tipo = (String) locationData.get("type");
        String dimension = (String) locationData.get("dimension");

        List residentsUrls = new ArrayList();
        Object residentsObj = locationData.get("residents");
        if (residentsObj instanceof List) {
            residentsUrls = (List) residentsObj;
        }

        int aliveCount = 0;
        int deadCount = 0;
        int unknownCount = 0;

        if (!residentsUrls.isEmpty()) {
            StringBuilder idsBuilder = new StringBuilder();
            for (int i = 0; i < residentsUrls.size(); i++) {
                String url = residentsUrls.get(i).toString();
                int lastSlashIndex = url.lastIndexOf('/');
                String charId = url.substring(lastSlashIndex + 1);
                idsBuilder.append(charId);
                if (i < residentsUrls.size() - 1) {
                    idsBuilder.append(",");
                }
            }

            Object charactersResponse = restClient.get()
                    .uri("/character/" + idsBuilder.toString())
                    .retrieve()
                    .body(Object.class);

            List charactersList = new ArrayList();
            if (charactersResponse instanceof List) {
                charactersList = (List) charactersResponse;
            } else if (charactersResponse instanceof Map) {
                charactersList.add(charactersResponse);
            }

            for (Object item : charactersList) {
                if (item instanceof Map) {
                    Map character = (Map) item;
                    String status = (String) character.get("status");
                    if ("Alive".equals(status)) {
                        aliveCount++;
                    } else if ("Dead".equals(status)) {
                        deadCount++;
                    } else {
                        unknownCount++;
                    }
                }
            }
        }

        Map<String, Integer> estadoResidentes = new LinkedHashMap<>();
        estadoResidentes.put("Alive", aliveCount);
        estadoResidentes.put("Dead", deadCount);
        estadoResidentes.put("unknown", unknownCount);

        int totalResidentes = residentsUrls.size();

        return new LocationCensusDTO(locId, nombre, tipo, dimension, totalResidentes, estadoResidentes);
    }
}