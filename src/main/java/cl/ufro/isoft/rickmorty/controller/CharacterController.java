package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.LostCharacterDTO;
import cl.ufro.isoft.rickmorty.service.CharacterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/characters")
public class CharacterController {

    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @GetMapping("/lost")
    public ResponseEntity<List<LostCharacterDTO>> getLostCharacters() {
        List<LostCharacterDTO> result = characterService.getLostCharacters();
        return ResponseEntity.ok(result);
    }
}