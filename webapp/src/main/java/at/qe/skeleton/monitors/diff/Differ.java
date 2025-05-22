package at.qe.skeleton.monitors.diff;

import lombok.Getter;

/**
 * Abstract base class representing a generic differ mechanism.
 * <p>
 * It holds a label describing the differ and a StringBuilder used to accumulate
 * difference output. Subclasses must implement the {@link #appendDiff()} method
 * to define how differences are appended.
 */
@Getter
public abstract class Differ {
    private final String label;
    private final StringBuilder sb;

    protected Differ(String label, StringBuilder sb) {
        this.label = label;
        this.sb = sb;
    }

    /**
     * Abstract method to append the differences to the internal StringBuilder.
     * Subclasses must provide an implementation that defines how to represent
     * the differences.
     */
    public abstract void appendDiff();
}
