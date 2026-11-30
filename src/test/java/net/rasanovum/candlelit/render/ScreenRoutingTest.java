package net.rasanovum.candlelit.render;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScreenRoutingTest {
    private final ScreenRouting routing = new ScreenRouting();

    @Test void normalRouteStaysTinted() {
        gameplay();
        normalScreen();
        assertFalse(routing.isExcluded());
        normalScreen();
        assertFalse(routing.isExcluded());
        gameplay();
        assertFalse(routing.isExcluded());
    }

    @Test void excludedRootPropagatesThroughDescendants() {
        gameplay();
        excludedScreen();
        assertTrue(routing.isExcluded());
        normalScreen();
        assertTrue(routing.isExcluded());
        normalScreen();
        assertTrue(routing.isExcluded());
    }

    @Test void gameplayClearsInheritedExclusion() {
        excludedScreen();
        normalScreen();
        gameplay();
        assertFalse(routing.isExcluded());
        normalScreen();
        assertFalse(routing.isExcluded());
    }

    @Test void containerStartsNewRoute() {
        excludedScreen();
        routing.update(true, true, false);
        assertFalse(routing.isExcluded());
        normalScreen();
        assertFalse(routing.isExcluded());
    }

    @Test void directlyExcludedContainerStillPropagatesExclusion() {
        excludedScreen();
        routing.update(true, true, true);
        assertTrue(routing.isExcluded());
        normalScreen();
        assertTrue(routing.isExcluded());
    }

    private void gameplay() { routing.update(false, false, true); }
    private void normalScreen() { routing.update(true, false, false); }
    private void excludedScreen() { routing.update(true, false, true); }
}
