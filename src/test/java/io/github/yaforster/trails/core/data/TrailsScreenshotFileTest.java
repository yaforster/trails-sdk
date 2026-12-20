package io.github.yaforster.trails.core.data;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.yaforster.trails.core.TrailsTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TrailsScreenshotFileTest extends TrailsTest {

    @DisplayName("Should detect PNG when image type")
    @Test
    void imageType_shouldDetectPng() {
        TrailsScreenshotFile file = screenshotFile("image.png", pngBytes());

        assertThat(file.imageType()).isEqualTo(ImageType.PNG);
    }

    @DisplayName("Should keep client filename as metadata when filename")
    @Test
    void filename_shouldKeepClientFilenameAsMetadata() {
        TrailsScreenshotFile file = screenshotFile("renamed.txt", pngBytes());

        assertThat(file.filename()).isEqualTo("renamed.txt");
    }

    @DisplayName("Should return content length when size")
    @Test
    void size_shouldReturnContentLength() {
        byte[] content = pngBytes();
        TrailsScreenshotFile file = screenshotFile("image.png", content);

        assertThat(file.size()).isEqualTo(content.length);
    }

    @DisplayName("Should defensively copy input when content")
    @Test
    void content_shouldDefensivelyCopyInput() {
        byte[] content = pngBytes();
        TrailsScreenshotFile file = screenshotFile("image.png", content);
        content[1] = 0x00;

        assertThat(file.content()[1]).isEqualTo((byte) 0x50);
    }

    @DisplayName("Should not expose internal array when content")
    @Test
    void content_shouldNotExposeInternalArray() {
        TrailsScreenshotFile file = screenshotFile("image.png", pngBytes());
        byte[] content = file.content();
        content[1] = 0x00;

        assertThat(file.content()[1]).isEqualTo((byte) 0x50);
    }

}
