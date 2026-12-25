
package com.borderlessai.borderlessai.controller;

import com.borderlessai.borderlessai.model.Regulation;
import com.borderlessai.borderlessai.service.RegulationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/regulations")
@CrossOrigin(origins = "*")
public class RegulationController {

    private final RegulationService service;

    public RegulationController(RegulationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Regulation> getAllRegulations() {
        return service.getAllRegulations();
    }

    @GetMapping("/country/{country}")
    public List<Regulation> getRegulationsByCountry(
            @PathVariable String country) {
        return service.getRegulationsByCountry(country);
    }

    @GetMapping("/country/{country}/industry/{industry}")
    public List<Regulation> getRegulationsByCountryAndIndustry(
            @PathVariable String country,
            @PathVariable String industry) {
        return service.getRegulationsByCountryAndIndustry(
                country, industry);
    }

    @PostMapping
    public Regulation addRegulation(@RequestBody Regulation regulation) {
        return service.saveRegulation(regulation);
    }

    @DeleteMapping("/{id}")
    public String deleteRegulation(@PathVariable Long id) {
        service.deleteRegulation(id);
        return "Regulation deleted successfully!";
    }
}