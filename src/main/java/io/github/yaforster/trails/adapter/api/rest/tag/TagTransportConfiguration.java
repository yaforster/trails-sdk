package io.github.yaforster.trails.adapter.api.rest.tag;

import io.github.yaforster.trails.sdk.composition.TrailsComposition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires global tag operations to the active persistence provider. */
@Configuration(proxyBeanMethods = false)
public class TagTransportConfiguration {

    @Bean
    TagController tagController(TrailsComposition composition) {
        return new TagController(composition.persistence()
                                            .ports()
                                            .tagDatabaseService());
    }
}
