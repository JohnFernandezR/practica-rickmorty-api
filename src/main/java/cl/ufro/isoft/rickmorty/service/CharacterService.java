package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.dto.LostCharacterDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CharacterService {

    private final RestClient restClient;

    public CharacterService() {
        this.restClient = RestClient.create("https://rickandmortyapi.com/api");
    }

    @SuppressWarnings("rawtypes")
    public List<LostCharacterDTO> getLostCharacters() {
        StringBuilder idsBuilder = new StringBuilder();
        for (int i = 1; i <= 100; i++) {
            idsBuilder.append(i);
            if (i < 100) {
                idsBuilder.append(",");
            }
        }

        List characters = restClient.get()
                .uri("/character/" + idsBuilder.toString())
                .retrieve()
                .body(List.class);

        List<LostCharacterDTO> lostCharacters = new ArrayList<>();

        if (characters == null) {
            return lostCharacters;
        }

        for (Object item : characters) {
            Map character = (Map) item;
            String status = (String) character.get("status");
            String species = (String) character.get("species");

            if ("unknown".equals(status) && "Alien".equals(species)) {
                int id = ((Number) character.get("id")).intValue();
                String name = (String) character.get("name");
                String gender = (String) character.get("gender");

                String currentLocation = "unknown";
                Object locationObj = character.get("location");
                if (locationObj instanceof Map) {
                    Map locationMap = (Map) locationObj;
                    Object locName = locationMap.get("name");
                    if (locName != null) {
                        currentLocation = locName.toString();
                    }
                }

                int episodeCount = 0;
                Object episodeObj = character.get("episode");
                if (episodeObj instanceof List) {
                    List episodeList = (List) episodeObj;
                    episodeCount = episodeList.size();
                }

                LostCharacterDTO dto = new LostCharacterDTO(id, name, gender, currentLocation, episodeCount);
                lostCharacters.add(dto);
            }
        }

        return lostCharacters;
    }
}