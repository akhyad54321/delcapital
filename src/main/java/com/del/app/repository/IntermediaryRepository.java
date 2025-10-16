package com.del.app.repository;

import com.del.app.entity.Intermediary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IntermediaryRepository extends JpaRepository<Intermediary, String> {

    @Query("SELECT MAX(intermediaryCode) FROM Intermediary")
    Integer findMaxIntermediaryCode();

    Boolean existsByIntermediaryName(String intermediaryName);

}
