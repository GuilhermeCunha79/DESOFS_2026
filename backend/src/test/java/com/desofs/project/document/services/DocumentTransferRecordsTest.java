package com.desofs.project.document.services;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTransferRecordsTest {

    @Test
    void validatedUpload_ExposesConstructorValues() {
        byte[] content = "pdf".getBytes(StandardCharsets.UTF_8);

        ValidatedUpload upload = new ValidatedUpload(content, "application/pdf");

        assertThat(upload.content()).isSameAs(content);
        assertThat(upload.detectedContentType()).isEqualTo("application/pdf");
        assertThat(upload.toString()).contains("detectedContentType=application/pdf");
    }

    @Test
    void validatedUpload_UsesRecordEqualitySemantics() {
        byte[] content = "pdf".getBytes(StandardCharsets.UTF_8);

        ValidatedUpload upload = new ValidatedUpload(content, "application/pdf");
        ValidatedUpload sameValues = new ValidatedUpload(content, "application/pdf");
        ValidatedUpload sameBytesDifferentArray = new ValidatedUpload("pdf".getBytes(StandardCharsets.UTF_8),
                "application/pdf");
        ValidatedUpload differentType = new ValidatedUpload(content, "text/plain");

        assertThat(upload).isEqualTo(upload);
        assertThat(upload).isEqualTo(sameValues);
        assertThat(upload.hashCode()).isEqualTo(sameValues.hashCode());
        assertThat(upload).isNotEqualTo(sameBytesDifferentArray);
        assertThat(upload).isNotEqualTo(differentType);
        assertThat(upload).isNotEqualTo(null);
        assertThat(upload).isNotEqualTo("application/pdf");
    }

    @Test
    void documentDownload_ExposesConstructorValues() {
        byte[] content = "download".getBytes(StandardCharsets.UTF_8);

        DocumentDownload download = new DocumentDownload(content, "text/plain", "report.txt");

        assertThat(download.content()).isSameAs(content);
        assertThat(download.contentType()).isEqualTo("text/plain");
        assertThat(download.filename()).isEqualTo("report.txt");
        assertThat(download.toString())
                .contains("contentType=text/plain")
                .contains("filename=report.txt");
    }

    @Test
    void documentDownload_UsesRecordEqualitySemantics() {
        byte[] content = "download".getBytes(StandardCharsets.UTF_8);

        DocumentDownload download = new DocumentDownload(content, "text/plain", "report.txt");
        DocumentDownload sameValues = new DocumentDownload(content, "text/plain", "report.txt");
        DocumentDownload sameBytesDifferentArray = new DocumentDownload("download".getBytes(StandardCharsets.UTF_8),
                "text/plain", "report.txt");
        DocumentDownload differentContentType = new DocumentDownload(content, "application/pdf", "report.txt");
        DocumentDownload differentFilename = new DocumentDownload(content, "text/plain", "other.txt");

        assertThat(download).isEqualTo(download);
        assertThat(download).isEqualTo(sameValues);
        assertThat(download.hashCode()).isEqualTo(sameValues.hashCode());
        assertThat(download).isNotEqualTo(sameBytesDifferentArray);
        assertThat(download).isNotEqualTo(differentContentType);
        assertThat(download).isNotEqualTo(differentFilename);
        assertThat(download).isNotEqualTo(null);
        assertThat(download).isNotEqualTo("report.txt");
    }
}