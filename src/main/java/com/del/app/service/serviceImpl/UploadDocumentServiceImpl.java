package com.del.app.service.serviceImpl;

import com.del.app.service.IUploadDocumentService;
import com.del.app.service.serviceImpl.utils.UploadDocumentServiceUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadDocumentServiceImpl extends UploadDocumentServiceUtils implements IUploadDocumentService {
    private static final Logger logger = LogManager.getLogger(UploadDocumentServiceImpl.class);

    @Override
    public String upload(MultipartFile file, String folderPath, String folderName) {
        logger.info("UploadDocumentServiceImpl - Inside upload method");
        return uploadDocuments(file, folderPath, folderName);
    }
}
