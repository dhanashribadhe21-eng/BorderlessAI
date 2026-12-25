package com.borderlessai.borderlessai.controller;

import com.borderlessai.borderlessai.model.Risk;
import com.borderlessai.borderlessai.service.RiskService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risks")
@CrossOrigin(origins = "*")
public class RiskController {

    private final RiskService riskService;

    public RiskController(RiskService riskService) {
        this.riskService = riskService;
    }

    @PostMapping
    public Risk saveRisk(@RequestBody Risk risk) {
        return riskService.saveRisk(risk);
    }

    @GetMapping
    public List<Risk> getAllRisks() {
        return riskService.getAllRisks();
    }
}