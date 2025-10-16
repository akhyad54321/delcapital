package com.del.app.repository;

import com.del.app.entity.MasterExcelTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MasterExcelTemplateRepository extends JpaRepository<MasterExcelTemplate,Long> {
}
