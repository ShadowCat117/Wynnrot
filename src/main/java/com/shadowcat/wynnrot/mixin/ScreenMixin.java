/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.mixin;

import com.shadowcat.wynnrot.config.BouncingQueenOptions;
import com.shadowcat.wynnrot.config.WynnrotConfig;
import com.shadowcat.wynnrot.data.AnimatedSprite;
import com.shadowcat.wynnrot.data.Sprite;
import com.shadowcat.wynnrot.ui.widgets.WynnGPTButton;
import com.shadowcat.wynnrot.utils.ComponentUtils;
import com.shadowcat.wynnrot.utils.GuiGraphicsUtils;
import com.shadowcat.wynnrot.utils.MixinUtils;
import com.shadowcat.wynnrot.utils.WynnUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
    @Unique
    private static final long adStartTime = System.currentTimeMillis();

    @Inject(
            method = "init(II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V"),
            order = 999)
    private void onScreenInitPre(CallbackInfo ci) {
        if (!MixinUtils.onWynncraft()) return;

        Screen screen = (Screen) (Object) this;
        if (WynnrotConfig.wynnGpt() && screen instanceof ChatScreen chatScreen) {
            addWynnGptButton(chatScreen);
        }
    }

    @Inject(
            method = "rebuildWidgets()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V"),
            order = 999)
    private void onRebuildWidgetsPre(CallbackInfo ci) {
        if (!MixinUtils.onWynncraft()) return;

        Screen screen = (Screen) (Object) this;
        if (WynnrotConfig.wynnGpt() && screen instanceof ChatScreen chatScreen) {
            addWynnGptButton(chatScreen);
        }
    }

    @Inject(
            method = "extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;extractDeferredElements()V"))
    private void extractPreDeferredElements(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (!MixinUtils.onWynncraft()) return;

        Screen screen = (Screen) (Object) this;
        if (screen instanceof AbstractContainerScreen<?> abstractContainerScreen) {
            if (WynnrotConfig.adBanner()) {
                long elapsed = System.currentTimeMillis() - adStartTime;
                int frame = AnimatedSprite.AD_BANNER.getFrame(elapsed);

                int x = abstractContainerScreen.leftPos + (abstractContainerScreen.imageWidth - 234) / 2;
                int y = abstractContainerScreen.topPos + abstractContainerScreen.imageHeight + 8;

                GuiGraphicsUtils.submitAnimatedSprite(guiGraphics, AnimatedSprite.AD_BANNER, frame, x, y, 234, 30);
            }

            if (WynnrotConfig.morphItMorphIt()
                    && WynnUtils.isMorphedOut()
                    && abstractContainerScreen instanceof InventoryScreen) {
                GuiGraphicsUtils.submitTexture(
                        guiGraphics,
                        Sprite.MORPHIT_MORPHIT.identifier(),
                        abstractContainerScreen.leftPos + 26,
                        abstractContainerScreen.topPos + 8,
                        66,
                        72,
                        Sprite.MORPHIT_MORPHIT.width(),
                        Sprite.MORPHIT_MORPHIT.height());
            }
        }
    }

    @Inject(
            method = "extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At("RETURN"))
    private void extractPost(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (!MixinUtils.onWynncraft() || WynnrotConfig.dancingQueen() == BouncingQueenOptions.NOWHERE) return;

        Screen screen = (Screen) (Object) this;
        boolean isContainer = screen instanceof AbstractContainerScreen<?>;
        boolean isInventory = screen instanceof InventoryScreen;

        if (!shouldRenderQueen(isContainer, isInventory, WynnrotConfig.dancingQueen())) return;

        ComponentUtils.submitDancingQueen(guiGraphics);
    }

    @Unique
    private boolean shouldRenderQueen(boolean isContainer, boolean isInventory, BouncingQueenOptions option) {
        if (option == BouncingQueenOptions.EVERYWHERE) {
            return true;
        } else if (option == BouncingQueenOptions.ALL_CONTAINERS && isContainer) {
            return true;
        } else if (option == BouncingQueenOptions.INVENTORY && isInventory) {
            return true;
        } else {
            return option == BouncingQueenOptions.ALL_SCREENS;
        }
    }

    @Unique
    private void addWynnGptButton(ChatScreen chatScreen) {
        chatScreen.width -= 60;

        chatScreen.addRenderableWidget(new WynnGPTButton(chatScreen.width, chatScreen.height - 14, 58, 12));
    }
}
