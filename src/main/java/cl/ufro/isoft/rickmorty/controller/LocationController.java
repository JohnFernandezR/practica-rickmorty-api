package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.LocationCensusDTO;
import cl.ufro.isoft.rickmorty.service.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/{id}/census")
    public ResponseEntity<Object> getLocationCensus(@PathVariable int id) {
        LocationCensusDTO census = locationService.getLocationCensus(id);

        if (census == null) {
            Map<String, String> errorBody = new LinkedHashMap<>();
            errorBody.put("error", "Ubicación '" + id + "' no encontrada");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorBody);
        }

        return ResponseEntity.ok(census);
    }
}