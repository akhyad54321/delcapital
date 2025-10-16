package com.del.app.cache;

import com.del.app.entity.MasterExcelHeadersTemplate;
import com.del.app.repository.MasterExcelHeadersTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class MasterExcelHeadersTemplateCache {
    @Autowired
    private MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;
    @Lazy
    @Bean
    public Map<Long, Map<Long, String>> getMasterExcelHeadersTemplate() {
        Map<Long, Map<Long, String>> masterExcelHeaderTemplateMap = masterExcelHeadersTemplateRepository.findAll().stream().collect(
                Collectors.groupingBy(masterExcelHeadersTemplate -> masterExcelHeadersTemplate.getTemplateId(), Collectors.toMap(
                                MasterExcelHeadersTemplate::getExcelColumnNumber,
                                MasterExcelHeadersTemplate::getHeaderName
                        )
                ));
        return masterExcelHeaderTemplateMap;
    }

}
