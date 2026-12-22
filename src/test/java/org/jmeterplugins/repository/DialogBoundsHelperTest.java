package org.jmeterplugins.repository;

import org.junit.Test;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Rectangle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DialogBoundsHelperTest {

    @Test
    public void test1080pAt150PercentScalingMinusTaskbar() {
        // 1920x1080 at 150% DPI scaling -> 1280x720 logical pixels, 48px bottom taskbar
        Rectangle screenBounds = new Rectangle(0, 0, 1280, 720);
        Insets taskbar = new Insets(0, 0, 48, 0);

        Rectangle usable = DialogBoundsHelper.computeUsableBounds(screenBounds, taskbar);
        assertEquals(new Rectangle(0, 0, 1280, 672), usable);

        Rectangle dialog = DialogBoundsHelper.computeResponsiveBounds(usable);
        assertEquals(1024, dialog.width);
        assertEquals((int) Math.floor(672 * 0.90), dialog.height);
        assertTrue("Dialog must fit within usable bounds", usable.contains(dialog));
        assertEquals(128, dialog.x);
        assertEquals((672 - dialog.height) / 2, dialog.y);
    }

    @Test
    public void test1366x768At125PercentScalingMinusTaskbar() {
        // 1366x768 at 125% DPI scaling -> ~1093x614 logical pixels, 40px bottom taskbar
        Rectangle screenBounds = new Rectangle(0, 0, 1093, 614);
        Insets taskbar = new Insets(0, 0, 40, 0);

        Rectangle usable = DialogBoundsHelper.computeUsableBounds(screenBounds, taskbar);
        assertEquals(new Rectangle(0, 0, 1093, 574), usable);

        Rectangle dialog = DialogBoundsHelper.computeResponsiveBounds(usable);
        assertEquals((int) Math.floor(1093 * 0.90), dialog.width);
        assertEquals((int) Math.floor(574 * 0.90), dialog.height);
        assertTrue("Dialog must fit within usable bounds", usable.contains(dialog));
        assertEquals((1093 - dialog.width) / 2, dialog.x);
        assertEquals((574 - dialog.height) / 2, dialog.y);
    }

    @Test
    public void testLargeExternalMonitorCappedAtDefaultMax() {
        // 2560x1440 at 100% scaling, 40px bottom taskbar
        Rectangle screenBounds = new Rectangle(0, 0, 2560, 1440);
        Insets taskbar = new Insets(0, 0, 40, 0);

        Rectangle usable = DialogBoundsHelper.computeUsableBounds(screenBounds, taskbar);
        Rectangle dialog = DialogBoundsHelper.computeResponsiveBounds(usable);

        assertEquals(DialogBoundsHelper.DEFAULT_MAX_WIDTH, dialog.width);
        assertEquals(DialogBoundsHelper.DEFAULT_MAX_HEIGHT, dialog.height);
        assertTrue("Dialog must fit within usable bounds", usable.contains(dialog));
        assertEquals((2560 - 1024) / 2, dialog.x);
        assertEquals((1400 - 768) / 2, dialog.y);
    }

    @Test
    public void testDraggingLargeDialogOntoSmallerSecondaryMonitorWithNegativeCoords() {
        // Secondary monitor positioned to the left of primary: 1920x1080 @ 150% -> (-1280, 0, 1280, 720)
        Rectangle leftMonitor = new Rectangle(-1280, 0, 1280, 720);
        Rectangle leftUsable = DialogBoundsHelper.computeUsableBounds(leftMonitor, new Insets(0, 0, 48, 0));

        // Dialog originally sized 1024x768 on large primary monitor, dragged partially off-left/bottom
        Rectangle draggedBounds = new Rectangle(-1400, 100, 1024, 768);
        Rectangle clamped = DialogBoundsHelper.clampBoundsToScreen(draggedBounds, leftUsable);

        assertEquals(1024, clamped.width);
        assertEquals(672, clamped.height);
        assertEquals(-1280, clamped.x);
        assertEquals(0, clamped.y);
        assertTrue("Clamped dialog must fit within secondary monitor usable bounds", leftUsable.contains(clamped));

        // Secondary monitor above-left with narrower width (1366x768 @ 125% -> 1093x614)
        Rectangle upperLeftMonitor = new Rectangle(-1093, -614, 1093, 614);
        Rectangle upperLeftUsable = DialogBoundsHelper.computeUsableBounds(upperLeftMonitor, new Insets(40, 0, 0, 0));
        Rectangle draggedUpper = new Rectangle(-50, -50, 1150, 768);
        Rectangle clampedUpper = DialogBoundsHelper.clampBoundsToScreen(draggedUpper, upperLeftUsable);

        assertEquals(1093, clampedUpper.width);
        assertEquals(574, clampedUpper.height);
        assertEquals(-1093, clampedUpper.x);
        assertEquals(-574, clampedUpper.y);
        assertTrue("Clamped dialog must fit within upper-left monitor usable bounds",
                upperLeftUsable.contains(clampedUpper));
    }

    @Test
    public void testHeadlessFallbackNeverThrows() {
        Rectangle fallback = DialogBoundsHelper.getUsableScreenBounds(null);
        assertNotNull(fallback);
        assertTrue(fallback.width > 0 && fallback.height > 0);

        Dimension size = DialogBoundsHelper.computeResponsiveSize(fallback);
        assertTrue(size.width > 0 && size.height > 0);
        DialogBoundsHelper.resolveOwnerOrWindowGraphicsConfiguration(null);
    }
}
