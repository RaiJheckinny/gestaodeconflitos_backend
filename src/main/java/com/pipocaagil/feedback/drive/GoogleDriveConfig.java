package com.pipocaagil.feedback.drive;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Collections;

@Configuration
public class GoogleDriveConfig {

    @Bean
    public Drive googleDriveClient(
            @Value("${google.drive.credentials-path:classpath:service-account.json}") String credentialsPath
    ) throws Exception {
        String path = (credentialsPath == null || credentialsPath.isBlank())
                ? "classpath:service-account.json"
                : credentialsPath.trim();

        InputStream credentialsStream;

        if (path.startsWith("classpath:")) {
            String resource = path.substring("classpath:".length());
            credentialsStream = new ClassPathResource(resource).getInputStream();
        } else if (path.startsWith("src/main/resources/")) {
            String resource = path.substring("src/main/resources/".length());
            ClassPathResource classPathResource = new ClassPathResource(resource);
            credentialsStream = classPathResource.exists()
                    ? classPathResource.getInputStream()
                    : new FileInputStream(path);
        } else {
            credentialsStream = new FileInputStream(path);
        }

        GoogleCredentials credentials = GoogleCredentials
                .fromStream(credentialsStream)
                .createScoped(Collections.singletonList(DriveScopes.DRIVE_FILE));

        return new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials)
        )
                .setApplicationName("PontoComum API")
                .build();
    }
}