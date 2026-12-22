package net.rasanovum.candlelit.render;

import net.rasanovum.candlelit.config.CandlelitConfig;
import net.rasanovum.candlelit.light.LightTint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuiTintTest {
    private static final LightTint DIM = new LightTint(0.5f, 0.6f, 0.7f);

    @Test void nestedSuspensionsRestoreTintOnlyAfterLastPop() {
        GuiTint.begin(DIM);
        GuiTint.pushUntinted();
        GuiTint.pushUntinted();
        try {
            assertEquals(LightTint.WHITE, GuiTint.current());
            GuiTint.popUntinted();
            assertEquals(LightTint.WHITE, GuiTint.current());
            GuiTint.popUntinted();
            assertEquals(DIM, GuiTint.current());
        } finally {
            GuiTint.popUntinted();
            GuiTint.popUntinted();
            GuiTint.end();
        }
        assertEquals(LightTint.WHITE, GuiTint.current());
    }

    @Test void suspensionCanSpanTintBeginAndEnd() {
        GuiTint.pushUntinted();
        try {
            GuiTint.begin(DIM);
            assertEquals(LightTint.WHITE, GuiTint.current());
            GuiTint.end();
            GuiTint.begin(DIM);
            assertEquals(LightTint.WHITE, GuiTint.current());
        } finally {
            GuiTint.popUntinted();
        }
        try { assertEquals(DIM, GuiTint.current()); }
        finally { GuiTint.end(); }
    }

    @Test void extraPopsAndInactiveScopesDoNotPoisonNextTint() {
        GuiTint.popUntinted();
        GuiTint.pushUntinted();
        assertEquals(LightTint.WHITE, GuiTint.current());
        GuiTint.popUntinted();
        GuiTint.popUntinted();
        GuiTint.begin(DIM);
        try { assertEquals(DIM, GuiTint.current()); }
        finally { GuiTint.end(); }
    }

    @Test void disabledOverlayStaysUntintedAcrossNestedScopes() {
        boolean enabled = CandlelitConfig.enableOverlay;
        CandlelitConfig.enableOverlay = false;
        GuiTint.pushUntinted();
        try {
            GuiTint.beginOverlay(0);
            GuiTint.pushUntinted();
            assertEquals(LightTint.WHITE, GuiTint.current());
            GuiTint.popUntinted();
            GuiTint.end();
            assertEquals(LightTint.WHITE, GuiTint.current());
        } finally {
            GuiTint.popUntinted();
            GuiTint.popUntinted();
            GuiTint.end();
            CandlelitConfig.enableOverlay = enabled;
        }
    }

    @Test void leakedSuspensionInsideScopeDoesNotPoisonNextScope() {
        GuiTint.begin(DIM);
        GuiTint.pushUntinted();
        assertEquals(LightTint.WHITE, GuiTint.current());
        GuiTint.end();

        GuiTint.begin(DIM);
        try {
            assertEquals(DIM, GuiTint.current());
        } finally {
            GuiTint.end();
        }
    }
}
