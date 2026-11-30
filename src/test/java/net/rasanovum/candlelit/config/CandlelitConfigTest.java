package net.rasanovum.candlelit.config;

import eu.midnightdust.lib.config.MidnightConfig.Entry;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CandlelitConfigTest {
    @Test void exposesAllSevenClientOptionsWithOriginalDefaults() throws Exception {
        var expected = Map.of(
                "enabled", true,
                "minBrightness", 0.4f,
                "tintStrength", 1.0f,
                "enableOverlay", true,
                "sunsetTint", true,
                "transitionSeconds", 0.12f,
                "excludedScreens", List.of());
        int entries = 0;
        for (var field : CandlelitConfig.class.getDeclaredFields()) {
            if (!field.isAnnotationPresent(Entry.class)) continue;
            assertTrue(expected.containsKey(field.getName()));
            assertEquals(expected.get(field.getName()), field.get(null));
            entries++;
        }
        assertEquals(expected.size(), entries);
        assertSlider("minBrightness", 1);
        assertSlider("tintStrength", 1);
        assertSlider("transitionSeconds", 1);
    }

    private static void assertSlider(String field, double max) throws Exception {
        Entry entry = CandlelitConfig.class.getField(field).getAnnotation(Entry.class);
        assertTrue(entry.isSlider());
        assertEquals(0.0, entry.min());
        assertEquals(max, entry.max());
    }
}
