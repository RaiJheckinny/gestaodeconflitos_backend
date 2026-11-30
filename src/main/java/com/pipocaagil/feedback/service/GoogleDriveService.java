package com.pipocaagil.feedback.service;

import com.google.api.client.http.InputStreamContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.Permission;
import com.pipocaagil.feedback.occurrences.dto.FileDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;

@Service
public class GoogleDriveService {

    private final Drive driveClient;

    @Value("${google.drive.folder-id:}")
    private String folderId;

    public GoogleDriveService(Drive driveClient) {
        this.driveClient = driveClient;
    }

    public FileDTO uploadFile(MultipartFile multipartFile) throws IOException {
        String originalName = multipartFile.getOriginalFilename() != null
                ? multipartFile.getOriginalFilename()
                : "arquivo_anexado";

        String contentType = multipartFile.getContentType() != null
                ? multipartFile.getContentType()
                : "application/octet-stream";

        File fileMetadata = new File();
        fileMetadata.setName(originalName);
        if (folderId != null && !folderId.isBlank()) {
            fileMetadata.setParents(Collections.singletonList(folderId));
        }

        InputStreamContent mediaContent = new InputStreamContent(
                contentType,
                multipartFile.getInputStream()
        );
        mediaContent.setLength(multipartFile.getSize());

        File uploaded = driveClient.files()
                .create(fileMetadata, mediaContent)
                .setFields("id, name, webViewLink, webContentLink")
                .setSupportsAllDrives(true)
                .execute();

        Permission permission = new Permission()
                .setType("anyone")
                .setRole("reader");

        driveClient.permissions()
                .create(uploaded.getId(), permission)
                .setSupportsAllDrives(true)
                .execute();

        String fileUrl = uploaded.getWebViewLink() != null
                ? uploaded.getWebViewLink()
                : uploaded.getWebContentLink();

        return new FileDTO(uploaded.getName(), fileUrl);
    }
}