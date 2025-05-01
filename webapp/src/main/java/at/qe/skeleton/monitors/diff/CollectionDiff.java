package at.qe.skeleton.monitors.diff;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class CollectionDiff <T> extends Differ<T> {

    private final Collection<T> oldC;
    private final Collection<T> newC;

    public CollectionDiff(String label, Collection<T> oldC, Collection<T> newC, StringBuilder sb) {
        super(label, sb);
        this.oldC = oldC;
        this.newC = newC;
    }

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
                    temp.append("(none)");
                } else {
                    for (T item : negativeC) {
                        temp.append("\t\t").append(item.toString()).append("\n");
                    }
                }

                temp.append("\tAdded new ").append(super.getLabel()).append(": \n");
                if (positiveC.isEmpty()) {
                    temp.append("(none)");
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
