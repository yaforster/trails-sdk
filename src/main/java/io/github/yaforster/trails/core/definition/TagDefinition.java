package io.github.yaforster.trails.core.definition;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

/** Editable user-facing fields for a global tag. */
public record TagDefinition(String label, String description) {
    public TagDefinition {
        Objects.requireNonNull(label, "Tag label is required");
        label = Normalizer.normalize(label.strip(), Normalizer.Form.NFC);
        if (label.isEmpty()) {
            throw new IllegalArgumentException("Tag label must not be blank");
        }
    }

    public String normalizedLabel() {
        return Normalizer.normalize(label.strip(), Normalizer.Form.NFC)
                         .toLowerCase(Locale.ROOT);
    }

    public String normalizedValue() {
        return label;
    }
}
