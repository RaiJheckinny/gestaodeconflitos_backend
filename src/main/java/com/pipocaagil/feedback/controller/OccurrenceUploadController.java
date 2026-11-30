package com.pipocaagil.feedback.controller;

import com.pipocaagil.feedback.occurrences.dto.FileDTO;
import com.pipocaagil.feedback.service.GoogleDriveService;
import com.pipocaagil.feedback.users.dto.FileAttachmentDTO;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/users/perfil/occurrence")
public class OccurrenceUploadController {

    private final GoogleDriveService googleDriveService;

    public OccurrenceUploadController(GoogleDriveService googleDriveService) {
        this.googleDriveService = googleDriveService;
    }

    @PostMapping(value = "/upload-drive", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileDTO> uploadToDrive(@RequestParam("file") MultipartFile file) throws Exception {
        FileDTO result = googleDriveService.uploadFile(file);
        return ResponseEntity.ok(result);
    }
}
