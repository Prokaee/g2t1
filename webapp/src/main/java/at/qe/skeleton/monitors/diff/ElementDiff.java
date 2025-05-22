package at.qe.skeleton.monitors.diff;

import lombok.Getter;

import java.util.Objects;

/**
 * Concrete implementation of {@link Differ} that compares two elements of type {@code T}
 * and appends their difference to a StringBuilder.
 *
 * @param <T> the type of the elements being compared
 */
@Getter
public class ElementDiff <T> extends Differ {

    private final T oldI;
    private final T newI;

    /**
     * Constructs an ElementDiff with a label, the old element, the new element, and a StringBuilder
     * to append the differences.
     *
     * @param label the label describing this difference
     * @param oldI  the original element
     * @param newI  the new element
     * @param sb    the StringBuilder to accumulate the diff output
     */
    public ElementDiff(String label, T oldI, T newI, StringBuilder sb) {
        super(label, sb);
        this.oldI = oldI;
        this.newI = newI;
    }

    /**
     * Appends a description of the difference between {@code oldI} and {@code newI}
     * to the internal StringBuilder if they are not equal.
     * <p>
     * If {@code newI} is {@code null}, this method does nothing.
     * If an exception occurs during string conversion, a fallback message is appended.
     */
    @Override
    public void appendDiff() {
        if (newI == null) {
            return;
        }
            if (!Objects.equals(oldI, newI)) {
                try {
                    String temp = getLabel() +
                            " changed: " +
                            oldI +
                            " -> " +
                            newI +
                            "\n";
                    super.getSb().append(temp);
                } catch (Throwable e) {
                    super.getSb().append(getLabel()).append(" changed.").append("\n");
                }
            }
    }
}
