package net.rasanovum.candlelit.render;

final class ScreenRouting {
    private boolean inheritedExclusion;

    void update(boolean hasScreen, boolean container, boolean directlyExcluded) {
        inheritedExclusion = hasScreen && (directlyExcluded || !container && inheritedExclusion);
    }

    boolean isExcluded() { return inheritedExclusion; }
}
