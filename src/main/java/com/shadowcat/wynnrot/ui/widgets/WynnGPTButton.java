/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.ui.widgets;

import com.shadowcat.wynnrot.ui.screens.WynnGPTScreen;
import com.shadowcat.wynnrot.utils.McUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

public class WynnGPTButton extends AbstractButton {
    public WynnGPTButton(int x, int y, int width, int height) {
        super(x, y, width, height, Component.literal("WynnGPT"));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        int backgroundColor = McUtils.mc().options.getBackgroundColor(Integer.MIN_VALUE);

        guiGraphics.fill(
                this.getX(),
                this.getY(),
                this.getX() + this.width,
                this.getY() + this.height,
                isHovered ? backgroundColor + 0x00101010 : backgroundColor);

        Component label = this.getMessage();

        if (isHovered) {
            label = Component.empty().append(label).withColor(TextColor.YELLOW);

            guiGraphics.setTooltipForNextFrame(
                    Component.translatable("wynnrot.wynnGPT.tooltip"), guiGraphics.mouseX(), guiGraphics.mouseY());
        }

        this.extractScrollingStringOverContents(
                guiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE), label, 2);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        McUtils.setScreen(new WynnGPTScreen(McUtils.screen()));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
