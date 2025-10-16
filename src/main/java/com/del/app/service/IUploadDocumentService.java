package com.del.app.service;

import org.springframework.web.multipart.MultipartFile;

public interface IUploadDocumentService {
    String upload(MultipartFile file,String folderPath, String folderName);
}
