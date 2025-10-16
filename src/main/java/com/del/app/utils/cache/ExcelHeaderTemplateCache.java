package com.del.app.utils.cache;

import com.del.app.entity.MasterExcelHeadersTemplate;
import com.del.app.repository.MasterExcelHeadersTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ExcelHeaderTemplateCache {
    private static MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;
    private static final Map<Long, Map<String, Long>> excelHeaderTemplateMap = new LinkedHashMap<>();

    @Autowired
    public ExcelHeaderTemplateCache(MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository) {
        ExcelHeaderTemplateCache.masterExcelHeadersTemplateRepository = masterExcelHeadersTemplateRepository;
    }

    public static void loadExcelHeaderTemplateMap(){
        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAll();
        excelHeaderTemplateMap.clear();

        masterExcelHeadersTemplateList.forEach(masterExcelHeadersTemplate -> {

            Map<String, Long> innerMap = excelHeaderTemplateMap.get(masterExcelHeadersTemplate.getTemplateId());
            if (innerMap == null) {
                innerMap = new LinkedHashMap<>();
                excelHeaderTemplateMap.put(masterExcelHeadersTemplate.getTemplateId(), innerMap);
            }
            innerMap.put(masterExcelHeadersTemplate.getKeyName(), masterExcelHeadersTemplate.getExcelColumnNumber());
        });
    }

    public static Map<String, Long> getInnerMap(Long templateId) {
            return excelHeaderTemplateMap.get(templateId);
        }
    }


