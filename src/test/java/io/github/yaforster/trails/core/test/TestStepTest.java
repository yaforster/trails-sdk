package io.github.yaforster.trails.core.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TestStepTest {

    @Test
    @DisplayName("A single step forms one path")
    void shouldReturnOnePathForASingleStep() {
        TestStep step = new TestStep(mock(Action.class), List.of());

        List<List<TestStep>> paths = step.getTestPathsFromThisStep();

        assertEquals(List.of(List.of(step)), paths);
    }

    @Test
    @DisplayName("A chain keeps its steps in execution order")
    void shouldReturnChainInExecutionOrder() {
        TestStep last = new TestStep(mock(Action.class), List.of());
        TestStep middle = new TestStep(mock(Action.class), List.of(last));
        TestStep first = new TestStep(mock(Action.class), List.of(middle));

        List<List<TestStep>> paths = first.getTestPathsFromThisStep();

        assertEquals(List.of(List.of(first, middle, last)), paths);
    }

    @Test
    @DisplayName("A branch produces a path for each child")
    void shouldReturnOnePathForEachChild() {
        TestStep firstChild = new TestStep(mock(Action.class), List.of());
        TestStep secondChild = new TestStep(mock(Action.class), List.of());
        TestStep parent = new TestStep(mock(Action.class), List.of(firstChild, secondChild));

        List<List<TestStep>> paths = parent.getTestPathsFromThisStep();

        assertEquals(List.of(List.of(parent, firstChild), List.of(parent, secondChild)), paths);
    }

    @Test
    @DisplayName("Nested branches preserve each path and its order")
    void shouldReturnPathsForNestedBranches() {
        TestStep firstLeaf = new TestStep(mock(Action.class), List.of());
        TestStep secondLeaf = new TestStep(mock(Action.class), List.of());
        TestStep intermediate = new TestStep(mock(Action.class), List.of(firstLeaf));
        TestStep root = new TestStep(mock(Action.class), List.of(intermediate, secondLeaf));

        List<List<TestStep>> paths = root.getTestPathsFromThisStep();

        assertEquals(List.of(List.of(root, intermediate, firstLeaf), List.of(root, secondLeaf)), paths);
    }
}
