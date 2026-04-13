package usersInternalpages;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/**
 * FlowLayout that wraps lines to the container width (for JScrollPane: vertical scroll only).
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout() {
        super();
    }

    public WrapLayout(int align) {
        super(align);
    }

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        return computeSize(target, false);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return computeSize(target, true);
    }

    private Dimension computeSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int width = target.getWidth();
            if (width == 0) {
                width = Integer.MAX_VALUE;
            }
            Insets in = target.getInsets();
            int maxW = width - in.left - in.right;
            if (maxW <= 0) {
                maxW = 1;
            }
            int x = in.left;
            int y = in.top;
            int rowH = 0;
            int maxRowW = in.left;
            int n = target.getComponentCount();
            for (int i = 0; i < n; i++) {
                Component c = target.getComponent(i);
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                if (x > in.left && x + d.width > in.left + maxW) {
                    x = in.left;
                    y += rowH + getVgap();
                    rowH = 0;
                }
                if (x > in.left) {
                    x += getHgap();
                }
                x += d.width;
                rowH = Math.max(rowH, d.height);
                maxRowW = Math.max(maxRowW, x);
            }
            y += rowH;
            int prefW = Math.min(maxRowW, in.left + maxW) + in.right;
            return new Dimension(prefW, y + in.bottom);
        }
    }

    @Override
    public void layoutContainer(Container target) {
        synchronized (target.getTreeLock()) {
            Insets in = target.getInsets();
            int maxW = target.getWidth() - in.left - in.right;
            if (maxW <= 0) {
                maxW = 1;
            }
            int x = in.left;
            int y = in.top;
            int rowH = 0;
            int n = target.getComponentCount();
            for (int i = 0; i < n; i++) {
                Component c = target.getComponent(i);
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = c.getPreferredSize();
                if (x > in.left && x + d.width > in.left + maxW) {
                    x = in.left;
                    y += rowH + getVgap();
                    rowH = 0;
                }
                if (x > in.left) {
                    x += getHgap();
                }
                c.setBounds(x, y, d.width, d.height);
                rowH = Math.max(rowH, d.height);
                x += d.width;
            }
        }
    }
}
