package io.github.yaforster.trails.sdk.notification;
import io.github.yaforster.trails.core.notification.EmailRecipients;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class EmailRecipientsTest {

    @DisplayName("Should normalize domain while preserving local part case")
    @Test
    void shouldNormalizeDomainWhilePreservingLocalPartCase() {
        EmailRecipients recipients = new EmailRecipients(List.of(" Recipient@Example.com ", "recipient@example.com"));

        assertThat(recipients.values()).containsExactly("Recipient@example.com", "recipient@example.com");
    }

    @DisplayName("Should reject duplicate recipients after normalization")
    @Test
    void shouldRejectDuplicateRecipientsAfterNormalization() {
        assertThatIllegalArgumentException().isThrownBy(
                () -> new EmailRecipients(List.of("recipient@Example.com", "recipient@example.com")));
    }

    @DisplayName("Should reject invalid recipient")
    @Test
    void shouldRejectInvalidRecipient() {
        assertThatIllegalArgumentException().isThrownBy(() -> new EmailRecipients(List.of("not-an-email")));
    }

}
