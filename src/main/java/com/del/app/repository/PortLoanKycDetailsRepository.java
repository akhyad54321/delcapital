package com.del.app.repository;

import com.del.app.entity.PortLoanKycDetails;
import com.del.app.enums.KycDocType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortLoanKycDetailsRepository extends JpaRepository<PortLoanKycDetails, Long> {

    PortLoanKycDetails findByDocAttachmentNoAndKycDocType(String docAttachmentNo, KycDocType kycDocType);
    List<PortLoanKycDetails> findAllByDocAttachmentNo(String docAttachmentNo);
    List<PortLoanKycDetails> findAllByDelLoanId(String delLoanId);
}
