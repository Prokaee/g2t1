package at.qe.skeleton.monitors.diff;

import lombok.Getter;

import java.util.Objects;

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
