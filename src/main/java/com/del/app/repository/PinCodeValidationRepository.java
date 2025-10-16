package com.del.app.repository;

import com.del.app.entity.PinCodeValidation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PinCodeValidationRepository extends JpaRepository<PinCodeValidation,Long> {
    List<PinCodeValidation> findByMinPrefixLessThanEqualAndMaxPrefixGreaterThanEqual(String pincode, String pincode2);

}
