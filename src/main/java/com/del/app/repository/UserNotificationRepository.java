package com.del.app.repository;

import com.del.app.entity.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface UserNotificationRepository extends JpaRepository<UserNotification, String>, JpaSpecificationExecutor<UserNotification> {

    @Modifying
    @Transactional
    @Query(value = "UPDATE user_notification SET seen = true WHERE id IN ( SELECT id FROM user_notification WHERE id IN :idList ORDER BY creation_date DESC LIMIT :limit)", nativeQuery = true)
    void updateSeenByIds(@Param("idList") List<String> idList, @Param("limit") Integer limit);
    @Query("SELECT COUNT(un) FROM UserNotification un WHERE un.userId = :userId AND un.seen = :seen")
    Long findCountOfNotificationByUserId(@Param("userId") Long userId,@Param("seen")Boolean seen);

}
