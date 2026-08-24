package com.assistant.docsummary.controller;

import com.assistant.docsummary.model.SummaryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<SummaryResponse> handleMaxSizeException(MaxUploadSizeExceededException exc) {
        log.warn("Uploaded file exceeds maximum configured size: {}", exc.getMessage());
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(SummaryResponse.error("File size exceeds the allowed limit (max 25MB). Please upload a smaller file."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<SummaryResponse> handleIllegalArgumentException(IllegalArgumentException exc) {
        log.warn("Invalid client argument: {}", exc.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(SummaryResponse.error(exc.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<SummaryResponse> handleGenericException(Exception exc) {
        log.error("Unhandled error processing document: ", exc);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(SummaryResponse.error("An unexpected error occurred while processing the document: " + exc.getMessage()));
    }
}
