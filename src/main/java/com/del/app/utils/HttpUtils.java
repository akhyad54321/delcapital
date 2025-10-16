package com.del.app.utils;


import com.del.app.exception.UnsupportedDocumentException;
import org.apache.tika.Tika;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static com.del.app.constants.ErrorMsgConstants.UNSUPPORTED_FILE_TYPE;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.TEXT_PLAIN_VALUE;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.springframework.http.MediaType.*;


public final class HttpUtils {


    private HttpUtils() {
    }

    public static ResponseEntity<byte[]> fileDownloadResponseEntity(String fileName, byte[] data) throws IOException {
        return new ResponseEntity<>(data, contentDispositionHeaders(fileName, "attachment",data), HttpStatus.OK);
    }

    public static ResponseEntity<byte[]> fileViewResponseEntity(String fileName, byte[] data) throws IOException {
        return new ResponseEntity<>(data, contentDispositionHeaders(fileName, "inline",data), HttpStatus.OK);
    }

    private static HttpHeaders contentDispositionHeaders(String fileName, String actionType,byte[] attachmentBytes) throws IOException {
        String encoded = UriUtils.encodePath(fileName, UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, actionType + ";filename=\"" + encoded + "\"");
        headers.setContentType(getAttachmentType(attachmentBytes));
        return headers;
    }

    public static MediaType getAttachmentType(byte[] attachmentBytes) throws IOException {
        InputStream inputStream = new ByteArrayInputStream(attachmentBytes);
        Tika tika = new Tika();
        if (tika.detect(inputStream).equalsIgnoreCase(IMAGE_JPEG_VALUE))
            return MediaType.IMAGE_JPEG;
        else if (tika.detect(inputStream).equalsIgnoreCase(APPLICATION_PDF_VALUE))
            return MediaType.APPLICATION_PDF;
        else if (tika.detect(inputStream).equalsIgnoreCase(APPLICATION_TIKA_EXCEL_VALUE))
            return MediaType.parseMediaType(KEY_EXCEL_FILE_CONTENT_TYPE);
        else if (tika.detect(inputStream).equalsIgnoreCase(APPLICATION_MS_WORD) || tika.detect(inputStream).equalsIgnoreCase(KEY_DOC_FILE_CONTENT_TYPE))
            return MediaType.parseMediaType(KEY_DOC_FILE_CONTENT_TYPE);
        else if (tika.detect(inputStream).equalsIgnoreCase(TEXT_PLAIN_VALUE))
            return MediaType.parseMediaType(TEXT_PLAIN_VALUE);
        else if (tika.detect(inputStream).equalsIgnoreCase(AUDIO_FILE_TYPE))
            return MediaType.parseMediaType(AUDIO_FILE_TYPE);
        else if (tika.detect(inputStream).equalsIgnoreCase(VIDEO_FILE_VALUE))
            return MediaType.parseMediaType(VIDEO_FILE_VALUE);
        else if (tika.detect(inputStream).equalsIgnoreCase(IMAGE_PNG_VALUE))
            return IMAGE_PNG;
        throw new UnsupportedDocumentException(UNSUPPORTED_FILE_TYPE);
    }
}

