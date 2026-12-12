/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.utils;

import com.shadowcat.wynnrot.data.AnimatedSprite;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class GuiGraphicsUtils {
    public static void submitText(GuiGraphicsExtractor graphics, Component component, float x, float y, int colour) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.text(McUtils.font(), component, 0, 0, colour);
        graphics.pose().popMatrix();
    }

    public static void submitTexture(
            GuiGraphicsExtractor guiGraphics,
            Identifier identifier,
            int x,
            int y,
            int width,
            int height,
            int textureWidth,
            int textureHeight) {
        guiGraphics.blit(
                GuiPipeline.TEXTURED,
                identifier,
                x,
                y,
                0,
                0,
                width,
                height,
                textureWidth,
                textureHeight,
                textureWidth,
                textureHeight);
    }

    public static void submitAnimatedSprite(
            GuiGraphicsExtractor guiGraphics, AnimatedSprite sprite, int frame, int x, int y, int width, int height) {
        submitTexture(guiGraphics, sprite.getFrame(frame), x, y, width, height, sprite.width(), sprite.height());
    }

    public static void borders(GuiGraphicsExtractor guiGraphics, int x0, int y0, int x1, int y1, int colour) {
        guiGraphics.fill(x0, y0, x1 + 1, y0 + 1, colour);
        guiGraphics.fill(x0, y1, x1 + 1, y1 + 1, colour);
        guiGraphics.fill(x0, y0, x0 + 1, y1 + 1, colour);
        guiGraphics.fill(x1, y0, x1 + 1, y1 + 1, colour);
    }
}
