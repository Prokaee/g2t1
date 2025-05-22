package at.qe.skeleton.monitors.diff;

import java.util.Objects;

/**
 * Concrete implementation of {@link Differ} that compares two Boolean values
 * and appends a description of the difference to a StringBuilder.
 */
public class BooleanDiff extends Differ {

    private final Boolean oldB;
    private final Boolean newB;

    /**
     * Constructs a BooleanDiff with a label, old Boolean value, new Boolean value,
     * and a StringBuilder to append the difference description.
     *
     * @param label the label describing this difference
     * @param oldB  the original Boolean value (may be null)
     * @param newB  the new Boolean value
     * @param sb    the StringBuilder to accumulate the diff output
     */
    public BooleanDiff(String label, Boolean oldB, Boolean newB, StringBuilder sb) {
        super(label, sb);
        this.oldB = oldB;
        this.newB = newB;
    }

    /**
     * Appends a description of the difference between the old and new Boolean values
     * to the internal StringBuilder if the old value is non-null and differs from the new value.
     * <p>
     * If an exception occurs during appending, a fallback message is appended.
     */
    @Override
    public void appendDiff() {
        if (oldB == null) {
            return;
        }
        if (!Objects.equals(oldB, newB)) {
            try {
                String temp = getLabel() +
                        " set to: " +
                        newB +
                        '\n';
                getSb().append(temp);
            } catch (Throwable e) {
                getSb().append(getLabel()).append(" changed.").append('\n');
            }
        }
    }
}
