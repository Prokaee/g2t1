package at.qe.skeleton.monitors.diff;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Concrete implementation of {@link Differ} that compares two collections of elements of type {@code T}
 * and appends their differences (added and removed elements) to a StringBuilder.
 *
 * @param <T> the type of elements contained in the collections
 */
public class CollectionDiff <T> extends Differ {

    private final Collection<T> oldC;
    private final Collection<T> newC;

    /**
     * Constructs a CollectionDiff with a label, the old collection, the new collection,
     * and a StringBuilder to append the differences.
     *
     * @param label the label describing this difference
     * @param oldC  the original collection
     * @param newC  the new collection
     * @param sb    the StringBuilder to accumulate the diff output
     */
    public CollectionDiff(String label, Collection<T> oldC, Collection<T> newC, StringBuilder sb) {
        super(label, sb);
        this.oldC = oldC;
        this.newC = newC;
    }

    /**
     * Appends a description of the differences between {@code oldC} and {@code newC}
     * to the internal StringBuilder if the collections are not equal.
     * <p>
     * Differences are reported as elements removed from the old collection and added in the new collection.
     * <p>
     * If an exception occurs during string conversion, a fallback message is appended.
     */
    @Override
    public void appendDiff() {
        if (!oldC.equals(newC)) {

            Set<T> negativeC = new HashSet<>(oldC);
            negativeC.removeAll(newC);

            Set<T> positiveC = new HashSet<>(newC);
            positiveC.removeAll(oldC);

            try {
                getSb().append(getLabel()).append(" changed:\n");
                StringBuilder temp = new StringBuilder();

                temp.append("\tRemoved ").append(super.getLabel()).append(":\n");
                if (negativeC.isEmpty()) {
                    temp.append("(none)\n");
                } else {
                    for (T item : negativeC) {
                        temp.append("\t\t").append(item.toString()).append("\n");
                    }
                }

                temp.append("\tAdded ").append(super.getLabel()).append(": \n");
                if (positiveC.isEmpty()) {
                    temp.append("(none)\n");
                } else {
                    for (T item : positiveC) {
                        temp.append("\t\t").append(item.toString()).append("\n");
                    }
                }

                super.getSb().append(temp);
            } catch (Throwable e) {
                super.getSb().append(getLabel()).append("changed.");
            }
        }
    }
}
