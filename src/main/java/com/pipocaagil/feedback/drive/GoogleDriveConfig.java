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
import java.io.InputStream;

import java.nio.charset.StandardCharsets;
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

        try (InputStream stream = openCredentialsStream(
                credentialsBase64,
                credentialsPath
        )) {

            credentials = GoogleCredentials
                    .fromStream(stream)
                    .createScoped(
                            Collections.singletonList(DriveScopes.DRIVE_FILE)
                    );
        }

        return new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials)
        )
                .setApplicationName("PontoComum API")
                .build();
    }

    private InputStream openCredentialsStream(
            String credentialsValue,
            String credentialsPath
    ) throws Exception {

        // 1. Railway: aceita JSON original ou Base64
        if (credentialsValue != null && !credentialsValue.isBlank()) {

            String value = credentialsValue.trim();

            // Se começar com {, é JSON original
            if (value.startsWith("{")) {

                return new ByteArrayInputStream(
                        value.getBytes(StandardCharsets.UTF_8)
                );
            }

            // Caso contrário, tenta decodificar Base64
            try {

                String normalized = value.replaceAll("\\s+", "");

                byte[] decoded = Base64.getDecoder().decode(normalized);

                return new ByteArrayInputStream(decoded);

            } catch (IllegalArgumentException e) {

                throw new IllegalStateException(
                        "Credenciais do Google Drive não são JSON nem Base64 válido.",
                        e
                );
            }
        }

        // 2. Localmente: utiliza o arquivo do projeto
        String path = (credentialsPath == null || credentialsPath.isBlank())
                ? "src/main/resources/elite-garden-516313-d7-4c56129cae7d.json"
                : credentialsPath.trim();

        if (path.startsWith("classpath:")) {

            String resource = path.substring("classpath:".length());

            ClassPathResource file = new ClassPathResource(resource);

            if (!file.exists()) {
                throw new FileNotFoundException(
                        "Credenciais não encontradas: " + resource
                );
            }

            return file.getInputStream();
        }

        if (path.startsWith("src/main/resources/")) {

            String resource = path.substring("src/main/resources/".length());

            ClassPathResource file = new ClassPathResource(resource);

            if (file.exists()) {
                return file.getInputStream();
            }
        }

        return new FileInputStream(path);
    }
}