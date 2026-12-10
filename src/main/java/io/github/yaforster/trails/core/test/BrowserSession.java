package io.github.yaforster.trails.core.test;

import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportMove;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportMoveDirection;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportMoveUnit;
import io.github.yaforster.trails.core.test.action.browser.ViewportCoordinates;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportDimensions;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportResizeOutcome;
import io.github.yaforster.trails.core.test.action.element.ElementValueSource;
import io.github.yaforster.trails.core.test.action.element.Locator;

import java.util.List;
import java.util.Optional;

/**
 * Represents a Browser that Trails operates.
 */
public interface BrowserSession {

    void open(String url);

    /**
     * Completes any provider-specific deferred initial document parsing. The default keeps existing browser adapters
     * unchanged.
     */
    default void completeInitialDocumentParsing() {
        // Most browser providers already wait for the document while opening the URL.
    }

    String captureScreenshot();

    String captureScreenshot(Locator locator);

    boolean elementExists(Locator locator);

    String click(Locator locator);

    void click(ViewportCoordinates coordinates);

    ViewportResizeOutcome resizeViewport(ViewportDimensions dimensions);

    String type(Locator locator, String value, boolean clearBeforeTyping, long delayAfterClearMillis);

    BrowserElementText readText(Locator locator);

    String readValue(Locator locator, ElementValueSource valueSource, String valueName);

    String select(Locator locator, String label);

    Optional<String> cookieValue(String name);

    String localStorageValue(String key);

    String sessionStorageValue(String key);

    void moveViewport(ViewportMove movement, ViewportMoveDirection direction, double amount, ViewportMoveUnit unit);

    void renderHtml(String html, int scrollTop);

    List<FileData> refreshDownloadedFiles();

    void clearDownloadedFiles();

    void close();

    /**
     * Ends the browser session and releases its session-owned downloads. Adapters may override this operation when
     * closing the browser already removes its managed download directory.
     */
    default void closeAndCleanUp() {
        RuntimeException cleanupFailure = null;
        try {
            clearDownloadedFiles();
        } catch (RuntimeException exception) {
            cleanupFailure = exception;
        }
        try {
            close();
        } catch (RuntimeException closeFailure) {
            if (cleanupFailure != null) {
                closeFailure.addSuppressed(cleanupFailure);
            }
            throw closeFailure;
        }
        if (cleanupFailure != null) {
            throw cleanupFailure;
        }
    }

}
