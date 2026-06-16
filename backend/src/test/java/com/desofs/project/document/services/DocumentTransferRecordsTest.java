package com.desofs.project.document.services;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTransferRecordsTest {

    @Test
    void documentDownload_UsesArrayContentForEqualsHashCodeAndToString() {
        DocumentDownload first = new DocumentDownload(new byte[] {1, 2, 3}, "application/pdf", "report.pdf");
        DocumentDownload second = new DocumentDownload(new byte[] {1, 2, 3}, "application/pdf", "report.pdf");

        assertThat(first)
                .isEqualTo(second)
                .hasSameHashCodeAs(second)
                .hasToString("DocumentDownload[content=[1, 2, 3], contentType=application/pdf, filename=report.pdf]");
    }

    @Test
    void validatedUpload_UsesArrayContentForEqualsHashCodeAndToString() {
        ValidatedUpload first = new ValidatedUpload(new byte[] {4, 5, 6}, "application/pdf");
        ValidatedUpload second = new ValidatedUpload(new byte[] {4, 5, 6}, "application/pdf");

        assertThat(first)
                .isEqualTo(second)
                .hasSameHashCodeAs(second)
                .hasToString("ValidatedUpload[content=[4, 5, 6], detectedContentType=application/pdf]");
    }
}
