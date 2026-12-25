package com.borderlessai.borderlessai.repository;

import com.borderlessai.borderlessai.model.Regulation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegulationRepository
        extends JpaRepository<Regulation, Long> {

    List<Regulation> findByCountryIgnoreCase(String country);

    List<Regulation> findByCountryIgnoreCaseAndIndustryIgnoreCase(
            String country, String industry);
}