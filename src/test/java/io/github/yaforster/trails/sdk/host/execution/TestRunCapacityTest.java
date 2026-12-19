package io.github.yaforster.trails.sdk.host.execution;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestRunCapacityTest {

    @DisplayName("Reserves batch capacity atomically across all starts")
    @Test
    void reservesBatchCapacityAtomicallyAcrossAllStarts() {
        TestRunCapacity capacity = new TestRunCapacity(1, 1);
        capacity.reserve(2);

        assertThatThrownBy(() -> capacity.reserve(1)).isInstanceOfSatisfying(TestRunCapacityException.class,
                exception -> org.assertj.core.api.Assertions.assertThat(exception.exceedsMaximumCapacity())
                                                            .isFalse());

        capacity.release();
        capacity.release();
        capacity.reserve(1);
    }

    @DisplayName("Rejects batch that can never fit configured capacity")
    @Test
    void rejectsBatchThatCanNeverFitConfiguredCapacity() {
        TestRunCapacity capacity = new TestRunCapacity(1, 1);

        assertThatThrownBy(() -> capacity.ensureWithinMaximum(3)).isInstanceOfSatisfying(TestRunCapacityException.class,
                exception -> org.assertj.core.api.Assertions.assertThat(exception.exceedsMaximumCapacity())
                                                            .isTrue());
    }
}
