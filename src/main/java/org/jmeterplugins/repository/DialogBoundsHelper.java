package org.jmeterplugins.repository;

import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;

/**
 * Computes responsive, DPI- and taskbar-aware dialog bounds across single and multi-monitor setups.
 */
public final class DialogBoundsHelper {
    public static final int DEFAULT_MAX_WIDTH = 1024;
    public static final int DEFAULT_MAX_HEIGHT = 768;
    public static final double DEFAULT_SCREEN_COVERAGE = 0.90;

    private DialogBoundsHelper() {
    }

    /**
     * Subtracts monitor insets (such as the Windows taskbar) from monitor bounds.
     */
    public static Rectangle computeUsableBounds(Rectangle screenBounds, Insets screenInsets) {
        if (screenBounds == null) {
            return new Rectangle(0, 0, DEFAULT_MAX_WIDTH, DEFAULT_MAX_HEIGHT);
        }
        int left = screenInsets != null ? Math.max(0, screenInsets.left) : 0;
        int top = screenInsets != null ? Math.max(0, screenInsets.top) : 0;
        int right = screenInsets != null ? Math.max(0, screenInsets.right) : 0;
        int bottom = screenInsets != null ? Math.max(0, screenInsets.bottom) : 0;

        int width = Math.max(1, screenBounds.width - left - right);
        int height = Math.max(1, screenBounds.height - top - bottom);
        return new Rectangle(screenBounds.x + left, screenBounds.y + top, width, height);
    }

    /**
     * Returns usable bounds for the given GraphicsConfiguration, falling back to
     * GraphicsEnvironment.getMaximumWindowBounds() when gc is unavailable.
     */
    public static Rectangle getUsableScreenBounds(GraphicsConfiguration gc) {
        if (gc != null) {
            Rectangle bounds = gc.getBounds();
            Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
            return computeUsableBounds(bounds, insets);
        }
        if (!GraphicsEnvironment.isHeadless()) {
            return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        }
        return new Rectangle(0, 0, DEFAULT_MAX_WIDTH, DEFAULT_MAX_HEIGHT);
    }

    /**
     * Resolves the GraphicsConfiguration for the owner window's active monitor,
     * falling back to the window itself or the default screen device.
     */
    public static GraphicsConfiguration resolveOwnerOrWindowGraphicsConfiguration(Window window) {
        if (window != null) {
            Window owner = window.getOwner();
            if (owner != null && owner.getGraphicsConfiguration() != null) {
                return owner.getGraphicsConfiguration();
            }
            if (window.getGraphicsConfiguration() != null) {
                return window.getGraphicsConfiguration();
            }
        }
        if (!GraphicsEnvironment.isHeadless()) {
            return GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();
        }
        return null;
    }

    public static Dimension computeResponsiveSize(Rectangle usableBounds) {
        return computeResponsiveSize(usableBounds, DEFAULT_MAX_WIDTH, DEFAULT_MAX_HEIGHT, DEFAULT_SCREEN_COVERAGE);
    }

    public static Dimension computeResponsiveSize(Rectangle usableBounds, int maxWidth, int maxHeight, double coverage) {
        if (usableBounds == null) {
            return new Dimension(maxWidth, maxHeight);
        }
        int usableWidth = Math.max(1, usableBounds.width);
        int usableHeight = Math.max(1, usableBounds.height);
        int width = Math.min(maxWidth, Math.max(1, (int) Math.floor(usableWidth * coverage)));
        int height = Math.min(maxHeight, Math.max(1, (int) Math.floor(usableHeight * coverage)));
        return new Dimension(Math.min(width, usableWidth), Math.min(height, usableHeight));
    }

    public static Rectangle computeCenteredBounds(Rectangle usableBounds, Dimension size) {
        if (usableBounds == null) {
            return new Rectangle(0, 0, size.width, size.height);
        }
        int width = Math.min(Math.max(1, size.width), Math.max(1, usableBounds.width));
        int height = Math.min(Math.max(1, size.height), Math.max(1, usableBounds.height));
        int x = usableBounds.x + (usableBounds.width - width) / 2;
        int y = usableBounds.y + (usableBounds.height - height) / 2;
        return new Rectangle(x, y, width, height);
    }

    public static Rectangle computeResponsiveBounds(Rectangle usableBounds) {
        return computeCenteredBounds(usableBounds, computeResponsiveSize(usableBounds));
    }

    /**
     * Shrinks and translates windowBounds so the entire window stays within usableBounds,
     * including monitors with negative virtual coordinates.
     */
    public static Rectangle clampBoundsToScreen(Rectangle windowBounds, Rectangle usableBounds) {
        if (usableBounds == null) {
            return new Rectangle(windowBounds);
        }
        int usableWidth = Math.max(1, usableBounds.width);
        int usableHeight = Math.max(1, usableBounds.height);
        int width = Math.min(Math.max(1, windowBounds.width), usableWidth);
        int height = Math.min(Math.max(1, windowBounds.height), usableHeight);

        int maxX = usableBounds.x + usableWidth - width;
        int maxY = usableBounds.y + usableHeight - height;
        int x = Math.max(usableBounds.x, Math.min(windowBounds.x, maxX));
        int y = Math.max(usableBounds.y, Math.min(windowBounds.y, maxY));
        return new Rectangle(x, y, width, height);
    }
}
