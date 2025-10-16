package com.del.app.repository;

import com.del.app.entity.PortLoanKycDetailsTemp;
import com.del.app.enums.KycDocType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortLoanKycDetailsTempRepository extends JpaRepository<PortLoanKycDetailsTemp, Long> {

    List<PortLoanKycDetailsTemp> findByDocAttachmentNoAndKycDetailSaved(String docAttachmentNo, Boolean kycDetailSaved);
    List<PortLoanKycDetailsTemp> findByDocAttachmentNoAndKycDocTypeIn(String docAttachmentNo, List<KycDocType> kycDocTypes);
    @Transactional
    @Modifying
    @Query("UPDATE PortLoanKycDetailsTemp e SET e.kycDetailSaved = true WHERE e.docAttachmentNo = :docAttachmentNo")
    void updateFlag(@Param("docAttachmentNo") String docAttachmentNo);
    @Transactional
    @Modifying
    void deleteByDocAttachmentNoAndKycDocType(String docAttachmentNo, KycDocType kycDocType);
    Boolean existsByDocAttachmentNoAndKycDocType(String docAttachmentNo, KycDocType kycDocType);
    Optional<PortLoanKycDetailsTemp> findByDocAttachmentNoAndKycDocType(String docAttachmentNo, KycDocType kycDocType);
    List<PortLoanKycDetailsTemp> findByDocAttachmentNo(String docAttachmentNo);
    List<PortLoanKycDetailsTemp> findAllByDelRequestNumber(String delRequestNumber);
}
