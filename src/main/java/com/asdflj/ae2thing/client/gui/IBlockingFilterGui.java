package com.asdflj.ae2thing.client.gui;

public interface IBlockingFilterGui {

    boolean ae2t$hasBlockingFilter();

    boolean ae2t$handleBlockingFilterClick(int mouseX, int mouseY, int mouseButton);

    boolean ae2t$hideBlockingFilterSlot(int x, int y, int w, int h);
}
