package at.qe.skeleton.monitors.diff;

import lombok.Getter;

@Getter
public abstract class Differ<T> {
    private final String label;
    private final StringBuilder sb;

    protected Differ(String label, StringBuilder sb) {
        this.label = label;
        this.sb = sb;
    }

    public abstract void appendDiff();
}
