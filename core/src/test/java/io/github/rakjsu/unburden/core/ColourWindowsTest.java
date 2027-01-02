package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class ColourWindowsTest {
    @Test
    void keysUseIdentityAndNeverCrossWorlds() {
        var windows = new ColourWindows();
        var world = new String("world");
        var resolver = new String("same");
        var first = windows.forResolver(world, resolver);
        assertSame(first, windows.forResolver(world, resolver));
        assertNotSame(first, windows.forResolver(world, new String("same")));
        assertNotSame(first, windows.forResolver(new String("world"), resolver));
    }

    @Test
    void ninthLiveResolverEvictsOnlyOneWindow() {
        var windows = new ColourWindows();
        var world = new Object();
        var keys = new Object[9];
        var saved = new ColourWindow[9];
        for (int i = 0; i < keys.length; i++) {
            keys[i] = new Object();
            saved[i] = windows.forResolver(world, keys[i]);
        }
        for (int i = 1; i < keys.length; i++) assertSame(saved[i], windows.forResolver(world, keys[i]));
        assertNotSame(saved[0], windows.forResolver(world, keys[0]));
    }
}
