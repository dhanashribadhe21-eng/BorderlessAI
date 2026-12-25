
package com.borderlessai.borderlessai.service;

import com.borderlessai.borderlessai.model.Regulation;
import com.borderlessai.borderlessai.repository.RegulationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegulationService {

    private final RegulationRepository repository;

    public RegulationService(RegulationRepository repository) {
        this.repository = repository;
    }

    public List<Regulation> getAllRegulations() {
        return repository.findAll();
    }

    public List<Regulation> getRegulationsByCountry(String country) {
        return repository.findByCountryIgnoreCase(country);
    }

    public List<Regulation> getRegulationsByCountryAndIndustry(
            String country, String industry) {
        return repository.findByCountryIgnoreCaseAndIndustryIgnoreCase(
                country, industry);
    }

    public Regulation saveRegulation(Regulation regulation) {
        return repository.save(regulation);
    }

    public void deleteRegulation(Long id) {
        repository.deleteById(id);
    }
}