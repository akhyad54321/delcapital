package com.del.app.repository;

import com.del.app.entity.BureauAccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BureauAccountTypeRepository extends JpaRepository<BureauAccountType, Long> {
    boolean existsByCode(String code);
}
