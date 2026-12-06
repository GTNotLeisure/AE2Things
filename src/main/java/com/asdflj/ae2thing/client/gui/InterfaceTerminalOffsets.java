package com.asdflj.ae2thing.client.gui;

import it.unimi.dsi.fastutil.ints.IntArrayList;

/** Cumulative heights for the terminal's half-open group and entry bounds. */
final class InterfaceTerminalOffsets {

    private final IntArrayList ends = new IntArrayList();

    void clear() {
        this.ends.clear();
    }

    void append(int height) {
        this.ends.add(this.height() + height);
    }

    int height() {
        return this.start(this.ends.size());
    }

    int start(int index) {
        return index == 0 ? 0 : this.ends.getInt(index - 1);
    }

    /** Returns the first bounds whose end exceeds y, or the size when past the end. */
    int firstEndingAfter(int y) {
        int low = 0;
        int high = this.ends.size();
        while (low < high) {
            final int mid = (low + high) >>> 1;
            if (this.ends.getInt(mid) <= y) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
