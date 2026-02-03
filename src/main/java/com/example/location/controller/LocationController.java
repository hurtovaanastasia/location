package com.example.location.controller;

import com.example.location.model.Location;
import com.example.location.model.Weather;
import com.example.location.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/location")
public class LocationController {

    @Autowired
    private LocationRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    public LocationController(LocationRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;

        if (repository.count() == 0) {
            repository.save(new Location(45.0182, 53.1959, "Penza"));
            repository.save(new Location(45.1839, 54.1874, "Saransk"));
        }
    }

    @GetMapping
    public List<Location> getAllLocations() {
        return (List<Location>) repository.findAll();
    }

    @GetMapping(params = "name")
    public Location getLocationByName(@RequestParam String name) {
        return repository.findByName(name).orElse(null);
    }

    @PostMapping
    public Location saveLocation(@RequestBody Location location) {
        return repository.save(location);
    }

    @PutMapping
    public Location updateLocation(@RequestParam String name, @RequestBody Location location) {
        Location existing = repository.findByName(name).orElse(null);
        if (existing != null) {
            existing.setLatitude(location.getLatitude());
            existing.setLongitude(location.getLongitude());
            existing.setName(location.getName());
            return repository.save(existing);
        }
        return repository.save(location);
    }

    @DeleteMapping
    public void deleteLocation(@RequestParam String name) {
        repository.findByName(name).ifPresent(repository::delete);
    }

    @GetMapping("/weather")
    public Weather getWeather(@RequestParam String name) {
        Location location = repository.findByName(name).orElse(null);
        if (location != null) {
            String url = String.format("http://localhost:8083/weather?lat=%s&lon=%s", location.getLatitude(), location.getLongitude());
            return restTemplate.getForObject(url, Weather.class);
        }
        return null;
    }
}