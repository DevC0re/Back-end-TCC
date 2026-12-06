package com.devcore.medup.services;

import com.azure.storage.blob.*;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.sas.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.*;
import javax.imageio.ImageIO;
import java.io.*;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.UUID;

@Service
public class ImageStorageService {
    private static final Logger LOG = LoggerFactory.getLogger(ImageStorageService.class);

    @Value("${medup.storage.connection-string}") private String connection;
    @Value("${medup.storage.container}") private String container;

    private BlobContainerClient client() {
        String normalized = connection == null ? "" : connection.strip();
        int length = normalized.length();
        if (length >= 2) {
            char first = normalized.charAt(0);
            if ((first == '"' || first == '\'') && normalized.charAt(length - 1) == first) {
                normalized = normalized.substring(1, length - 1).strip();
            }
        }
        if (normalized.isBlank()) {
            LOG.warn("Azure Blob: connectionConfigured=false");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Armazenamento não configurado.");
        }

        String[] settings = normalized.split(";");
        boolean developmentStorage = Arrays.stream(settings)
                .map(String::strip)
                .anyMatch("UseDevelopmentStorage=true"::equalsIgnoreCase);
        boolean hasAccountName = hasSetting(settings, "AccountName");
        boolean hasAccountKey = hasSetting(settings, "AccountKey");
        try {
            if (!developmentStorage && (!hasAccountName || !hasAccountKey)) {
                throw new IllegalArgumentException("Credencial Shared Key ausente.");
            }
            return new BlobContainerClientBuilder()
                    .connectionString(normalized)
                    .containerName(container)
                    .buildClient();
        } catch (IllegalArgumentException ex) {
            LOG.warn("Azure Blob: connectionConfigured=true, hasAccountName={}, hasAccountKey={}, "
                            + "containerConfigured={}, exceptionType={}",
                    hasAccountName, hasAccountKey, container != null && !container.isBlank(),
                    ex.getClass().getSimpleName());
            throw new IllegalArgumentException("Configuração de armazenamento inválida.");
        }
    }

    private static boolean hasSetting(String[] settings, String name) {
        String prefix = name + "=";
        return Arrays.stream(settings).map(String::strip)
                .anyMatch(setting -> setting.startsWith(prefix) && !setting.substring(prefix.length()).isBlank());
    }
    public String upload(MultipartFile file, String prefix) {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Imagem deve ter até 5 MB.");
        String format;
        try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Formato inválido");
            var reader = readers.next();
            try {
                reader.setInput(input);
                format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                if ((!format.equals("jpeg") && !format.equals("png")) || (long)reader.getWidth(0)*reader.getHeight(0)>20_000_000) throw new IOException("Formato ou dimensão inválidos");
                if (reader.read(0)==null) throw new IOException("Imagem inválida");
            } finally { reader.dispose(); }
        } catch (IOException | RuntimeException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Envie JPEG ou PNG válido, até 20 megapixels."); }
        var key = prefix + "/" + UUID.randomUUID() + (format.equals("jpeg") ? ".jpg" : ".png");
        try (var in = new BufferedInputStream(file.getInputStream())) {
            var blob = client().getBlobClient(key);
            blob.upload(in, file.getSize(), false);
            try { blob.setHttpHeaders(new BlobHttpHeaders().setContentType("image/"+format)); }
            catch (RuntimeException ex) { safeDelete(key); throw ex; }
        } catch (IOException | RuntimeException ex) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Não foi possível armazenar a imagem."); }
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) { if (status != STATUS_COMMITTED) safeDelete(key); }
        });
        return key;
    }
    public String url(String key) {
        if (key == null || !(key.startsWith("profiles/") || key.startsWith("reviews/"))) return null;
        var blob = client().getBlobClient(key);
        var sas = new BlobServiceSasSignatureValues(OffsetDateTime.now().plusHours(1),new BlobSasPermission().setReadPermission(true));
        return blob.getBlobUrl()+"?"+blob.generateSas(sas);
    }
    public void deleteAfterCommit(String key) {
        if (key == null) return;
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { safeDelete(key); }
        }); else safeDelete(key);
    }
    private void safeDelete(String key) {
        if (!(key.startsWith("profiles/") || key.startsWith("reviews/"))) return;
        try { client().getBlobClient(key).deleteIfExists(); }
        catch (RuntimeException ex) { LOG.warn("Falha na limpeza de blob; revisar armazenamento."); }
    }
}
