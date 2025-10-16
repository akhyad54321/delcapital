package com.del.app.repository;

import com.del.app.entity.CommentsHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentsHistoryRepository extends JpaRepository<CommentsHistory,Long> {
}
