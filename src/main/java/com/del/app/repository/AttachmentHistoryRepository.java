package com.del.app.repository;

import com.del.app.entity.AttachmentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttachmentHistoryRepository extends JpaRepository<AttachmentHistory,String> {
}
