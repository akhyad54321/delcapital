package com.del.app.repository;

import com.del.app.entity.SuspenseEntries;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface SuspenseEntriesRepository extends JpaRepository<SuspenseEntries,String> , JpaSpecificationExecutor<SuspenseEntries> {
   @Query("SELECT s FROM SuspenseEntries s WHERE s.paymentTemplateId IN :idList")
   List<SuspenseEntries> findAllByPaymentTemplateIdIn(@Param("idList") List<String> id);

    List<SuspenseEntries> findAllByPaymentDate(Date date);
    Optional<SuspenseEntries> findByPaymentReferenceId(String paymentReferenceId);
}
