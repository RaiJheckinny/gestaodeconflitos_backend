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

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import java.util.Base64;
import java.util.Collections;

@Configuration
public class GoogleDriveConfig {

    @Bean
    public Drive googleDriveClient(

            @Value("${google.drive.credentials-base64:}")
            String credentialsBase64,

            @Value("${google.drive.credentials-path:src/main/resources/elite-garden-516313-d7-4c56129cae7d.json}")
            String credentialsPath

    ) throws Exception {

        GoogleCredentials credentials;

        // Carrega as credenciais do Google Drive
        try (InputStream credentialsStream =
                     openCredentialsStream(credentialsBase64, credentialsPath)) {

            credentials = GoogleCredentials
                    .fromStream(credentialsStream)
                    .createScoped(
                            Collections.singletonList(DriveScopes.DRIVE_FILE)
                    );
        }

        // Cria o cliente do Google Drive
        return new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials)
        )
                .setApplicationName("PontoComum API")
                .build();
    }

    private InputStream openCredentialsStream(
            String credentialsBase64,
            String credentialsPath
    ) throws IOException {

        // 1. Railway: utiliza as credenciais armazenadas em Base64
        if (credentialsBase64 != null && !credentialsBase64.isBlank()) {

            try {

                String normalizedBase64 = credentialsBase64.replaceAll("\\s+", "");

                byte[] credentialsBytes = Base64.getDecoder()
                        .decode(normalizedBase64);

                return new ByteArrayInputStream(credentialsBytes);

            } catch (IllegalArgumentException e) {

                throw new IllegalStateException(
                        "A variável GOOGLE_CREDENTIALS_BASE64 não contém um Base64 válido.",
                        e
                );
            }
        }

        // 2. Local: utiliza o caminho configurado no application.properties
        String path = (credentialsPath == null || credentialsPath.isBlank())
                ? "src/main/resources/elite-garden-516313-d7-4c56129cae7d.json"
                : credentialsPath.trim();

        // Caminho classpath
        if (path.startsWith("classpath:")) {

            String resource = path.substring("classpath:".length());

            ClassPathResource classPathResource =
                    new ClassPathResource(resource);

            if (!classPathResource.exists()) {

                throw new FileNotFoundException(
                        "Arquivo de credenciais não encontrado no classpath: " + resource
                );
            }

            return classPathResource.getInputStream();
        }

        // Caminho dentro de src/main/resources
        if (path.startsWith("src/main/resources/")) {

            String resource = path.substring("src/main/resources/".length());

            ClassPathResource classPathResource =
                    new ClassPathResource(resource);

            if (classPathResource.exists()) {
                return classPathResource.getInputStream();
            }

            return new FileInputStream(path);
        }

        // Caminho absoluto ou outro caminho físico
        return new FileInputStream(path);
    }
}