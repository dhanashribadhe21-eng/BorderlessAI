package com.borderlessai.borderlessai.service;

import com.borderlessai.borderlessai.model.Risk;
import com.borderlessai.borderlessai.repository.RiskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskService {

    private final RiskRepository riskRepository;

    public RiskService(RiskRepository riskRepository) {
        this.riskRepository = riskRepository;
    }

    public Risk saveRisk(Risk risk) {
        return riskRepository.save(risk);
    }

    public List<Risk> getAllRisks() {
        return riskRepository.findAll();
    }
}