package io.github.yaforster.trails.core.test.action.document;

import io.github.yaforster.trails.core.test.FileData;
import io.github.yaforster.trails.core.test.Result;
import io.github.yaforster.trails.core.test.TestExecutionContexts;
import io.github.yaforster.trails.core.test.result.ValidationFailure;
import io.github.yaforster.trails.core.test.result.Success;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CheckDownloadedDocumentTextActionTest {

    @DisplayName("Execute returns success and renders plain text proof when expected text exists")
    @Test
    void execute_returnsSuccessAndRendersPlainTextProof_whenExpectedTextExists() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.txt")
                                                                                    .expectedText("report approved")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "report.txt")));
        TestExecutionContexts.FakeDocumentExecution documents = new TestExecutionContexts.FakeDocumentExecution().extracted(
                new ExtractedDocumentContent("report.txt", "Quarterly Report Approved", "Plain text"));

        Result result = action.execute(TestExecutionContexts.withBrowser(browser, documents));

        assertInstanceOf(Success.class, result);
    }

    @DisplayName("Execute escapes and highlights the matched plain text proof")
    @Test
    void execute_escapesAndHighlightsTheMatchedPlainTextProof() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.txt")
                                                                                    .expectedText("Report Approved")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "report.txt")));
        TestExecutionContexts.FakeDocumentExecution documents = new TestExecutionContexts.FakeDocumentExecution().extracted(
                new ExtractedDocumentContent("report.txt", "<Report Approved>", "Plain text"));

        action.execute(TestExecutionContexts.withBrowser(browser, documents));

        assertTrue(browser.renderedHtml()
                          .contains("&lt;<mark>Report Approved</mark>&gt;"));
    }

    @DisplayName("Execute returns validation failure and proof when downloaded file is missing")
    @Test
    void execute_returnsValidationFailureAndProof_whenDownloadedFileIsMissing() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.txt")
                                                                                    .expectedText("expected")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "other.txt")));

        Result result = action.execute(TestExecutionContexts.withBrowser(browser));

        assertInstanceOf(ValidationFailure.class, result);
    }

    @DisplayName("Execute returns validation failure when PDF proof does not contain expected text")
    @Test
    void execute_returnsValidationFailure_whenPdfProofDoesNotContainExpectedText() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.pdf")
                                                                                    .expectedText("expected")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "report.pdf")));
        TestExecutionContexts.FakeDocumentExecution documents = new TestExecutionContexts.FakeDocumentExecution().pdf(
                true)
                                                                                                                 .extracted(
                                                                                                                         new ExtractedDocumentContent(
                                                                                                                                 "report.pdf",
                                                                                                                                 "Actual content",
                                                                                                                                 "PDF"));

        Result result = action.execute(TestExecutionContexts.withBrowser(browser, documents));

        assertInstanceOf(ValidationFailure.class, result);
    }

    @DisplayName("Execute renders PDF proof at provided scroll position")
    @Test
    void execute_rendersPdfProofAtProvidedScrollPosition() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.pdf")
                                                                                    .expectedText("expected")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "report.pdf")));
        TestExecutionContexts.FakeDocumentExecution documents = new TestExecutionContexts.FakeDocumentExecution().pdf(
                true)
                                                                                                                 .pdfProof(
                                                                                                                         new PdfVisualProof(
                                                                                                                                 "report.pdf",
                                                                                                                                 "expected",
                                                                                                                                 2,
                                                                                                                                 240,
                                                                                                                                 800,
                                                                                                                                 1200,
                                                                                                                                 "png"));

        action.execute(TestExecutionContexts.withBrowser(browser, documents));

        assertEquals(240, browser.renderedScrollTop());
    }

    @DisplayName("Execute returns validation failure when document port cannot read file")
    @Test
    void execute_returnsValidationFailure_whenDocumentPortCannotReadFile() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.txt")
                                                                                    .expectedText("expected")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "report.txt")));
        TestExecutionContexts.FakeDocumentExecution documents = new TestExecutionContexts.FakeDocumentExecution().failure(
                new DocumentTextExtractionException("corrupt"));

        Result result = action.execute(TestExecutionContexts.withBrowser(browser, documents));

        assertInstanceOf(ValidationFailure.class, result);
    }

    @DisplayName("Should preserve document validation failure when proof and screenshot rendering fail")
    @Test
    void shouldPreserveDocumentValidationFailure_whenProofAndScreenshotRenderingFail() {
        CheckDownloadedDocumentTextAction action = CheckDownloadedDocumentTextAction.builder()
                                                                                    .actionID(1L)
                                                                                    .label("document")
                                                                                    .fileName("report.txt")
                                                                                    .expectedText("expected")
                                                                                    .caseSensitive(false)
                                                                                    .build();
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().downloadedFiles(
                List.of(new FileData("content".getBytes(StandardCharsets.UTF_8), "report.txt")))
                                                                                                         .operationFailure(
                                                                                                                 new IllegalStateException(
                                                                                                                         "renderer unavailable"))
                                                                                                         .screenshotFailure(
                                                                                                                 new IllegalStateException(
                                                                                                                         "screenshot unavailable"));
        TestExecutionContexts.FakeDocumentExecution documents = new TestExecutionContexts.FakeDocumentExecution().failure(
                new DocumentTextExtractionException("corrupt"));

        Result result = action.execute(TestExecutionContexts.withBrowser(browser, documents));

        assertInstanceOf(ValidationFailure.class, result);
    }

}
