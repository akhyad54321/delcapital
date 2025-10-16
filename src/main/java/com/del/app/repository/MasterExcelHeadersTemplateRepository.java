package com.del.app.repository;

import com.del.app.entity.MasterExcelHeadersTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MasterExcelHeadersTemplateRepository extends JpaRepository<MasterExcelHeadersTemplate,Long> {
    List<MasterExcelHeadersTemplate> findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(Long templateId);
    List<MasterExcelHeadersTemplate> findAllIsMandatoryByTemplateIdOrderByExcelColumnNumber(Long templateId);
    List<MasterExcelHeadersTemplate> findByTemplateId(Long templateId);

    @Query(value = "SELECT MAX(excel_column_number) FROM master_excel_headers_template WHERE template_id =:templateId",nativeQuery = true )
    Integer getMaxExcelColumnNumberByTemplateId(@Param("templateId") Integer templateId);


}
