package com.del.app.service.serviceImpl.utils;

import com.del.app.entity.UploadDocument;
import com.del.app.exception.FileException;
import com.del.app.exception.NotFoundException;
import com.del.app.exception.UnsupportedDocumentException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.LoanMsgConstants.JPEG_CONTENT_TYPE;
import static com.del.app.constants.LoanMsgConstants.PDF_CONTENT_TYPE;

@Component
public class UploadDocumentServiceUtils {
    private static final Logger logger = LogManager.getLogger(UploadDocumentServiceUtils.class);

    public String uploadDocuments(MultipartFile file, String folderPath, String folderName) {
        logger.info("UploadDocumentServiceUtils - Inside uploadDocuments method");
        List<String> attachments = new ArrayList<>();
        if (!Files.exists(Paths.get(folderPath)))
            throw new NotFoundException(ERROR_FILE_PATH);
        UploadDocument document = new UploadDocument();
        if (!Files.exists(Paths.get(folderPath + folderName))) {
            File newFolder = new File(folderPath + folderName);
            if (!newFolder.mkdir())
                throw new NotFoundException(ERROR_FOLDER_CREATION);
        }
        if (file == null)
            throw new NotFoundException(ERROR_MISSING_FILE);
        if (!(file.getContentType().equals(JPEG_CONTENT_TYPE) || file.getContentType().equals(PDF_CONTENT_TYPE)
                || file.getContentType().equals(KEY_EXCEL_FILE_CONTENT_TYPE) || file.getContentType().equals(KEY_DOC_FILE_CONTENT_TYPE)
                || file.getContentType().equals(APPLICATION_MS_WORD)
                || file.getContentType().equals(TEXT_PLAIN_VALUE)
                || file.getContentType().equals(VIDEO_FILE_VALUE)
                || file.getContentType().equals(PNG_CONTENT_TYPE)
                || file.getContentType().equals(TEXT_CSV_VALUE)||file.getContentType().equals(AUDIO_FILE_TYPE)))
            throw new UnsupportedDocumentException(UNSUPPORTED_FILE_TYPE);

        try {
            int dotIndex = file.getOriginalFilename().lastIndexOf(".");
            String fileExtension = file.getOriginalFilename().substring(dotIndex);
            String fileName = file.getOriginalFilename().substring(0, dotIndex);
            document.setName(fileName + "-" + DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(LocalDateTime.now()) + fileExtension);
            document.setData(file.getBytes());
            saveDocument(folderPath, folderName, document, file);
        } catch (Exception ex) {
            throw new FileException();
        }
        String attach = folderPath + folderName + "/" + document.getName();
        attachments.add(attach);
        return attach;
    }

    private void saveDocument(String folderPath, String folderName, UploadDocument document, MultipartFile file) throws IOException {
        logger.info("UploadDocumentServiceUtils - Inside saveDocument method");
        String taskDocumentLatestPath = folderPath + folderName + "/";
        Path path = Paths.get(taskDocumentLatestPath + document.getName());
        Files.write(path, file.getBytes());
    }

}
