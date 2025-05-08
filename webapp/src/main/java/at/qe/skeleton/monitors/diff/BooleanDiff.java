package at.qe.skeleton.monitors.diff;

import java.util.Objects;

public class BooleanDiff extends Differ<Boolean> {

    private final Boolean oldB;
    private final Boolean newB;

    public BooleanDiff(String label, Boolean oldB, Boolean newB, StringBuilder sb) {
        super(label, sb);
        this.oldB = oldB;
        this.newB = newB;
    }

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
