package com.del.app.repository;

import com.del.app.entity.LoanAttachment;
import com.del.app.enums.LoanAttachmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanAttachmentRepository extends JpaRepository<LoanAttachment, String> {

    List<LoanAttachment> findAllByPortLoanDetailsId(Long portLoanDetailsId);

    Optional<LoanAttachment> findByPortLoanDetailsIdAndLoanAttachmentType(Long portLoanDetailsId, LoanAttachmentType loanAttachmentType);

}
