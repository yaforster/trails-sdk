package io.github.yaforster.trails.core.test.action.element;

import io.github.yaforster.trails.core.data.ElementType;
import java.util.Optional;

public record Locator(LocatorType type, String locatorString, Optional<ElementType> elementType) {

    public Locator(LocatorType type, String locatorString) {
        this(type, locatorString, Optional.empty());
    }

    public Locator(LocatorType type, String locatorString, ElementType elementType) {
        this(type, locatorString, Optional.ofNullable(elementType));
    }

}
