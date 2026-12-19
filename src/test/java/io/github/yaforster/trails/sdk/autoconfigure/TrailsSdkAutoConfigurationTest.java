package io.github.yaforster.trails.sdk.autoconfigure;

import io.github.yaforster.trails.adapter.api.TestExecutionEventHub;
import io.github.yaforster.trails.app.TestExecutionEventPublisher;
import io.github.yaforster.trails.app.services.CapabilitiesService;
import io.github.yaforster.trails.app.services.TestExecutionFacadeService;
import io.github.yaforster.trails.app.services.TestService;
import io.github.yaforster.trails.app.services.CapabilityContribution;
import io.github.yaforster.trails.app.services.CapabilityContributor;
import io.github.yaforster.trails.core.CapabilityLabel;
import io.github.yaforster.trails.sdk.composition.AdapterId;
import io.github.yaforster.trails.sdk.composition.TrailsAuthenticationRegistration;
import io.github.yaforster.trails.sdk.composition.TrailsBrowserRegistration;
import io.github.yaforster.trails.sdk.composition.TrailsComposition;
import io.github.yaforster.trails.sdk.composition.TrailsPersistenceRegistration;
import io.github.yaforster.trails.sdk.composition.TrailsPrintingRegistration;
import io.github.yaforster.trails.sdk.composition.TrailsUserIdentity;
import io.github.yaforster.trails.sdk.notification.Notifier;
import io.github.yaforster.trails.sdk.notification.NotifierDispatcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class TrailsSdkAutoConfigurationTest {

    @Test
    @DisplayName("A complete composition starts successfully")
    void shouldStartWithCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    @DisplayName("A complete composition exposes TrailsComposition")
    void shouldExposeTrailsCompositionForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(TrailsComposition.class));
    }

    @Test
    @DisplayName("A complete composition exposes NotifierDispatcher")
    void shouldExposeNotifierDispatcherForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(NotifierDispatcher.class));
    }

    @Test
    @DisplayName("A complete composition exposes TestService")
    void shouldExposeTestServiceForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(TestService.class));
    }

    @Test
    @DisplayName("A complete composition exposes TestExecutionFacadeService")
    void shouldExposeTestExecutionFacadeServiceForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(TestExecutionFacadeService.class));
    }

    @Test
    @DisplayName("A complete composition exposes TestExecutionEventPublisher")
    void shouldExposeTestExecutionEventPublisherForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(TestExecutionEventPublisher.class));
    }

    @Test
    @DisplayName("A complete composition exposes TestExecutionEventHub")
    void shouldExposeTestExecutionEventHubForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(TestExecutionEventHub.class));
    }

    @Test
    @DisplayName("A complete composition exposes CapabilitiesService")
    void shouldExposeCapabilitiesServiceForCompleteComposition() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .run(context -> assertThat(context).hasSingleBean(CapabilitiesService.class));
    }

    @DisplayName("Should reject incomplete capability metadata")
    @Test
    void shouldRejectIncompleteCapabilityMetadata() {
        contextRunner().withUserConfiguration(CompositionWithoutBrowserCapability.class)
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasRootCauseMessage(
                                   "Missing capability labels: [FILE_DOWNLOAD_TIMEOUT_MILLIS]");
                       });
    }

    @DisplayName("Should reject missing required registrations")
    @Test
    void shouldRejectMissingRequiredRegistrations() {
        contextRunner().run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                                                   .hasMessageContaining(
                                                           "exactly one persistence registration is required, found 0")
                                                   .hasMessageContaining(
                                                           "exactly one browser registration is required, found 0");
        });
    }

    @DisplayName("Should reject multiple persistence registrations")
    @Test
    void shouldRejectMultiplePersistenceRegistrations() {
        contextRunner().withUserConfiguration(DuplicatePersistenceComposition.class)
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasMessageContaining(
                                   "exactly one persistence registration is required, found 2");
                       });
    }

    @DisplayName("Should reject multiple authentication registrations")
    @Test
    void shouldRejectMultipleAuthenticationRegistrations() {
        contextRunner().withUserConfiguration(DuplicateAuthenticationComposition.class)
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasMessageContaining(
                                   "at most one authentication registration is allowed, found 2");
                       });
    }

    @DisplayName("Should reject authentication registration without every trails role")
    @Test
    void shouldRejectAuthenticationRegistrationWithoutEveryTrailsRole() {
        contextRunner().withUserConfiguration(AuthenticationWithoutRolesComposition.class)
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasMessageContaining(
                                   "trails.security.roles.test-manager, tester, admin, and deployment-reporter");
                       });
    }

    @DisplayName("Should reject customer security filter chain")
    @Test
    void shouldRejectCustomerSecurityFilterChain() {
        new org.springframework.boot.test.context.runner.WebApplicationContextRunner().withUserConfiguration(
                TrailsSecurityTestApplication.class, CustomerSecurityConfiguration.class)
                                                                                      .run(context -> {
                                                                                          assertThat(
                                                                                                  context).hasFailed();
                                                                                          assertThat(
                                                                                                  context.getStartupFailure()).hasMessageContainingAll(
                                                                                                          "Customer SecurityFilterChain beans are not supported",
                                                                                                          "TrailsAuthenticationRegistration",
                                                                                                          "TrailsEndpointSecurity");
                                                                                      });
    }

    @DisplayName("Should reject duplicate notifier identifiers")
    @Test
    void shouldRejectDuplicateNotifierIdentifiers() {
        contextRunner().withUserConfiguration(DuplicateNotifierComposition.class)
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasMessageContaining(
                                   "notifier registration identifiers must be distinct");
                       });
    }

    @DisplayName("Should bind notifier dispatch limits")
    @Test
    void shouldBindNotifierDispatchLimits() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .withPropertyValues("trails.notification.dispatch.worker-count=2",
                               "trails.notification.dispatch.queue-capacity=3",
                               "trails.notification.dispatch.shutdown-timeout=5s")
                       .run(context -> {
                           assertThat(context).hasNotFailed();
                           assertThat(context.getBean(NotifierDispatchProperties.class)).isEqualTo(
                                   new NotifierDispatchProperties(2, 3, java.time.Duration.ofSeconds(5)));
                       });
    }

    @DisplayName("Should reject invalid notifier dispatch limits")
    @Test
    void shouldRejectInvalidNotifierDispatchLimits() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .withPropertyValues("trails.notification.dispatch.worker-count=-1")
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasRootCauseMessage(
                                   "Notifier worker count must be positive");
                       });
    }

    @DisplayName("Should bind test execution limits")
    @Test
    void shouldBindTestExecutionLimits() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .withPropertyValues("trails.execution.maximum-concurrent-runs=2",
                               "trails.execution.run-queue-capacity=0",
                               "trails.execution.maximum-concurrent-test-sets=3",
                               "trails.execution.shutdown-timeout=5s")
                       .run(context -> {
                           assertThat(context).hasNotFailed();
                           assertThat(context.getBean(TestExecutionProperties.class)).isEqualTo(
                                   new TestExecutionProperties(2, 0, 3, java.time.Duration.ofSeconds(5)));
                       });
    }

    @DisplayName("Should reject invalid test execution limits")
    @Test
    void shouldRejectInvalidTestExecutionLimits() {
        contextRunner().withUserConfiguration(CompleteComposition.class)
                       .withPropertyValues("trails.execution.maximum-concurrent-runs=0")
                       .run(context -> {
                           assertThat(context).hasFailed();
                           assertThat(context.getStartupFailure()).hasRootCauseMessage(
                                   "Maximum concurrent test runs must be positive");
                       });
    }

    private static ApplicationContextRunner contextRunner() {
        return new ApplicationContextRunner().withUserConfiguration(BootApplication.class);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class BootApplication {

    }

    @Configuration(proxyBeanMethods = false)
    static class CompleteComposition {

        @Bean
        @ConditionalOnProperty(name = "test.printer", matchIfMissing = true)
        TrailsPrintingRegistration printer() {
            return new TrailsPrintingRegistration(new AdapterId("test-printer"), mock());
        }

        @Bean
        TrailsPersistenceRegistration persistenceRegistration() {
            return TrailsSdkAutoConfigurationTest.persistenceRegistration("test-persistence");
        }

        @Bean
        TrailsBrowserRegistration browserRegistration() {
            return TrailsSdkAutoConfigurationTest.browserRegistration("test-browser");
        }

        @Bean
        CapabilityContributor browserCapabilityContributor() {
            return () -> java.util.List.of(
                    new CapabilityContribution(CapabilityLabel.FILE_DOWNLOAD_TIMEOUT_MILLIS, "30000"));
        }

    }

    @Configuration(proxyBeanMethods = false)
    static class CompositionWithoutBrowserCapability {

        @Bean
        TrailsPrintingRegistration printer() {
            return new TrailsPrintingRegistration(new AdapterId("test-printer"), mock());
        }

        @Bean
        TrailsPersistenceRegistration persistenceRegistration() {
            return TrailsSdkAutoConfigurationTest.persistenceRegistration("test-persistence");
        }

        @Bean
        TrailsBrowserRegistration browserRegistration() {
            return TrailsSdkAutoConfigurationTest.browserRegistration("test-browser");
        }

    }

    @Configuration(proxyBeanMethods = false)
    static class DuplicatePersistenceComposition extends CompleteComposition {

        @Bean
        TrailsPersistenceRegistration otherPersistenceRegistration() {
            return TrailsSdkAutoConfigurationTest.persistenceRegistration("other-persistence");
        }

    }

    @Configuration(proxyBeanMethods = false)
    static class DuplicateAuthenticationComposition extends CompleteComposition {

        @Bean
        TrailsAuthenticationRegistration firstAuthenticationRegistration() {
            return TrailsSdkAutoConfigurationTest.authenticationRegistration("first-authentication");
        }

        @Bean
        TrailsAuthenticationRegistration secondAuthenticationRegistration() {
            return TrailsSdkAutoConfigurationTest.authenticationRegistration("second-authentication");
        }

    }

    @Configuration(proxyBeanMethods = false)
    static class AuthenticationWithoutRolesComposition extends CompleteComposition {

        @Bean
        TrailsAuthenticationRegistration authenticationRegistration() {
            return TrailsSdkAutoConfigurationTest.authenticationRegistration("authentication");
        }

    }

    @Configuration(proxyBeanMethods = false)
    static class DuplicateNotifierComposition extends CompleteComposition {

        @Bean
        Notifier firstNotifier() {
            return new TestNotifier("test-notifier");
        }

        @Bean
        Notifier secondNotifier() {
            return new TestNotifier("test-notifier");
        }

    }

    @Configuration(proxyBeanMethods = false)
    static class CustomerSecurityConfiguration {

        @Bean
        SecurityFilterChain customerSecurityFilterChain(HttpSecurity httpSecurity) throws Exception {
            httpSecurity.authorizeHttpRequests(authorize -> authorize.anyRequest()
                                                                     .permitAll());
            return httpSecurity.build();
        }

    }

    private static TrailsPersistenceRegistration persistenceRegistration(String adapterId) {
        return new TrailsPersistenceRegistration(new AdapterId(adapterId),
                new TrailsPersistenceRegistration.Ports(mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(),
                        mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(),
                        mock()));
    }

    private static TrailsBrowserRegistration browserRegistration(String adapterId) {
        return new TrailsBrowserRegistration(new AdapterId(adapterId), mock());
    }

    private static TrailsAuthenticationRegistration authenticationRegistration(String adapterId) {
        return new TrailsAuthenticationRegistration(new AdapterId(adapterId), httpSecurity -> {
        }, authentication -> new TrailsUserIdentity(java.util.UUID.randomUUID()));
    }

}
