package com.borderlessai.borderlessai.repository;

import com.borderlessai.borderlessai.model.Risk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RiskRepository extends JpaRepository<Risk, Long> {

}