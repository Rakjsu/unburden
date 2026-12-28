package io.github.rakjsu.unburden;

/** Something that keeps the last time it was reported as hidden. Written by the thread that looks, read by the one that draws. */
public interface Veiled {
    int unburden$hiddenIn();

    void unburden$hiddenIn(int pass);
}
