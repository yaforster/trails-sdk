package io.github.yaforster.trails.core.data;

import io.github.yaforster.trails.core.TrailsTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class ImageTypeDetectorTest extends TrailsTest {

    @DisplayName("Should identify supported image types when detect")
    @Test
    void detect_shouldIdentifySupportedImageTypes() {
        assertThat(ImageTypeDetector.detect(pngBytes())).isEqualTo(ImageType.PNG);
    }

    @DisplayName("Should identify JPEG when detect")
    @Test
    void detect_shouldIdentifyJpeg() {
        assertThat(ImageTypeDetector.detect(jpegBytes())).isEqualTo(ImageType.JPEG);
    }

    @DisplayName("Should identify GIF when detect")
    @Test
    void detect_shouldIdentifyGif() {
        assertThat(ImageTypeDetector.detect(imageBytes("gif", 1, 1))).isEqualTo(ImageType.GIF);
    }

    @DisplayName("Should identify BMP when detect")
    @Test
    void detect_shouldIdentifyBmp() {
        assertThat(ImageTypeDetector.detect(imageBytes("bmp", 1, 1))).isEqualTo(ImageType.BMP);
    }

    @DisplayName("Should identify WEBP from riff and WEBP fragments when detect")
    @Test
    void detect_shouldIdentifyWebpFromRiffAndWebpFragments() {
        byte[] content = "RIFFxxxxWEBP".getBytes(StandardCharsets.US_ASCII);

        assertThat(ImageTypeDetector.detect(content)).isEqualTo(ImageType.WEBP);
    }

    @DisplayName("Should reject incomplete signature when detect")
    @Test
    void detect_shouldRejectIncompleteSignature() {
        assertThat(ImageTypeDetector.detect(Arrays.copyOf(pngSignatureBytes(), 7))).isEqualTo(ImageType.UNSUPPORTED);
    }

    @DisplayName("Should reject unsupported content when detect")
    @Test
    void detect_shouldRejectUnsupportedContent() {
        assertThat(ImageTypeDetector.detect("not an image".getBytes(StandardCharsets.US_ASCII))).isEqualTo(
                ImageType.UNSUPPORTED);
    }

    @DisplayName("Should return published format order when supported image types")
    @Test
    void supportedImageTypes_shouldReturnPublishedFormatOrder() {
        assertThat(ImageTypeDetector.supportedImageTypes()).containsExactly(ImageType.PNG, ImageType.JPEG,
                ImageType.GIF, ImageType.BMP, ImageType.WEBP);
    }

}
