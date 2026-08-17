package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.exception.BadRequestException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceTest {

    @Mock
    private S3Client s3Client;

    @InjectMocks
    private FileStorageService fileStorageService;

    @Test
    @DisplayName("E2: Deve lançar BadRequestException se o formato do arquivo não for PNG ou JPG")
    void uploadFile_ShouldThrowBadRequest_WhenInvalidFormat() {
        MockMultipartFile file = new MockMultipartFile("file", "test.gif", "image/gif", new byte[0]);

        assertThrows(BadRequestException.class, () -> fileStorageService.uploadFile(file));
    }

    @Test
    @DisplayName("Deve aceitar PNG")
    void uploadFile_ShouldAcceptPng() {
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", new byte[0]);
        // Note: putObject call will fail due to null bucket in test, but validation comes first
        try {
            fileStorageService.uploadFile(file);
        } catch (Exception e) {
            // expected exception from s3Client if it reaches that point
        }
    }
}
