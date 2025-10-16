package com.del.app.repository;

import com.del.app.entity.AlternateLender;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlternateLenderRepository extends JpaRepository<AlternateLender,Long> {
    List<AlternateLender> findAllByLenderCodeAndIsDeleted(String lenderCode, Boolean isDeleted);
    Boolean existsByAlternateNameAndIsDeleted(String alternateName, Boolean isDeleted);
    @Query("SELECT lenderCode FROM AlternateLender a WHERE a.alternateName = :alternateName")
    String findLenderCodeByAlternateName(@Param("alternateName")String alternateName);
    Optional<AlternateLender> findByAlternateName(String alternateName);
}
