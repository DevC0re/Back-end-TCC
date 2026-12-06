package com.devcore.medup.services;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageStorageServiceTest {
    private static final String ACCOUNT_KEY = Base64.getEncoder().encodeToString(new byte[64]);
    private static final String CONNECTION =
            "DefaultEndpointsProtocol=https;AccountName=meduptest;AccountKey=" + ACCOUNT_KEY;

    @Test
    void signsUrlWithOuterWhitespaceAndQuotesAndNoEndpointSuffix() {
        var uri = URI.create(service("  \"" + CONNECTION + "\"  ").url("profiles/test.png"));
        assertEquals("meduptest.blob.core.windows.net", uri.getHost());
        assertNotNull(uri.getRawQuery());
    }

    @Test
    void keepsDevelopmentStorageWorking() {
        var uri = URI.create(service("UseDevelopmentStorage=true").url("profiles/test.png"));
        assertEquals("127.0.0.1", uri.getHost());
        assertEquals(10000, uri.getPort());
    }

    @Test
    void returnsServiceUnavailableWhenAccountKeyIsMissing() throws IOException {
        var contents = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), "png", contents);
        var file = new MockMultipartFile("file", "test.png", "image/png", contents.toByteArray());
        var storage = service("DefaultEndpointsProtocol=https;AccountName=meduptest");

        var exception = assertThrows(ResponseStatusException.class, () -> storage.upload(file, "profiles"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    @Test
    void stillRejectsMalformedSettingsThroughTheSdk() {
        var storage = service(CONNECTION + ";segmento-invalido");
        assertThrows(IllegalArgumentException.class, () -> storage.url("profiles/test.png"));
    }

    private static ImageStorageService service(String connection) {
        var service = new ImageStorageService();
        ReflectionTestUtils.setField(service, "connection", connection);
        ReflectionTestUtils.setField(service, "container", "medup-images");
        return service;
    }
}
