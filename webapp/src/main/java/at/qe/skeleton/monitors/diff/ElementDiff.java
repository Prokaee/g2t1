package at.qe.skeleton.monitors.diff;

import lombok.Getter;

@Getter
public class ElementDiff <T> extends Differ<T> {

    private final T oldI;
    private final T newI;

    public ElementDiff(String label, T oldI, T newI, StringBuilder sb) {
        super(label, sb);
        this.oldI = oldI;
        this.newI = newI;
    }

    @Override
    public void appendDiff() {
        if (oldI == null) {
            return;
        }
        StringBuilder temp = new StringBuilder();
        try {
            if (!oldI.equals(newI)) {
                temp
                        .append(getLabel())
                        .append(" changed: ")
                        .append(oldI)
                        .append(" -> ")
                        .append(newI)
                        .append("\n");
                super.getSb().append(temp);
            }
        } catch (Throwable e) {
            super.getSb().append(getLabel()).append(" changed.");
        }
    }
}
