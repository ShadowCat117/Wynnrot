/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.ui.screens;

import com.shadowcat.wynnrot.data.Colours;
import com.shadowcat.wynnrot.utils.GuiGraphicsUtils;
import com.shadowcat.wynnrot.utils.McUtils;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

public class WynnGPTScreen extends Screen {
    private static final int PANEL_TOP = 2;
    private static final int PANEL_BOTTOM_MARGIN = 4;
    private static final int TITLE_TOP_MARGIN = 14;
    private static final float TITLE_SCALE = 4f;
    private static final int INPUT_VERTICAL_OFFSET = 12;
    private static final int INPUT_HEIGHT = 20;
    private static final int DOT_INTERVAL_MS = 350;
    private static final int TIMEOUT_MS = 4000;
    private static final int STATUS_INTERVAL_MS = 1200;

    private static final Component TITLE = Component.literal("WynnGPT")
            .withStyle(Style.EMPTY.withFont(
                    new FontDescription.Resource(Identifier.withDefaultNamespace("language/wynncraft"))));
    private static final List<Component> TOKEN_LIMIT_MESSAGES = List.of(
            Component.translatable("wynnrot.wynnGPT.thinking"),
            Component.translatable("wynnrot.wynnGPT.analyzingPrompt"),
            Component.translatable("wynnrot.wynnGPT.preparingResponse"),
            Component.translatable("wynnrot.wynnGPT.tokenLimit"));

    private final Screen previousScreen;

    private boolean awaitingResponse;
    private ResponseOutcome responseOutcome;
    private long responseStartedNanos;
    private EditBox inputBox;

    public WynnGPTScreen(Screen previousScreen) {
        super(Component.literal("WynnGPT"));

        this.previousScreen = previousScreen;
    }

    @Override
    protected void init() {
        if (awaitingResponse) {
            return;
        }

        int inputWidth = 200;
        int inputX = (rightPanelLeft() + rightPanelRight() - inputWidth) / 2;

        inputBox = this.addRenderableWidget(new EditBox(
                McUtils.font(),
                inputX,
                inputCenterY() - INPUT_HEIGHT / 2,
                inputWidth,
                INPUT_HEIGHT,
                inputBox,
                Component.empty()));
    }

    @Override
    protected void setInitialFocus() {
        if (inputBox != null) {
            this.setInitialFocus(inputBox);
        } else {
            super.setInitialFocus();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);

        int panelBottom = this.height - PANEL_BOTTOM_MARGIN;
        guiGraphics.fill(2, PANEL_TOP, this.width / 4, panelBottom, Colours.BLACK);
        GuiGraphicsUtils.borders(guiGraphics, 2, PANEL_TOP, this.width / 4, panelBottom, Colours.WHITE);

        GuiGraphicsUtils.submitText(guiGraphics, Component.literal("> New Chat"), 8, 16, Colours.WHITE);

        guiGraphics.fill(rightPanelLeft(), PANEL_TOP, rightPanelRight(), panelBottom, Colours.BLACK);
        GuiGraphicsUtils.borders(
                guiGraphics, rightPanelLeft(), PANEL_TOP, rightPanelRight(), panelBottom, Colours.WHITE);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((rightPanelLeft() + rightPanelRight()) / 2f, PANEL_TOP + TITLE_TOP_MARGIN);
        guiGraphics.pose().scale(TITLE_SCALE, TITLE_SCALE);
        guiGraphics.centeredText(McUtils.font(), TITLE, 0, 0, Colours.RAINBOW);
        guiGraphics.pose().popMatrix();

        int panelCenterX = (rightPanelLeft() + rightPanelRight()) / 2;
        if (awaitingResponse) {
            int textWidth = Math.max(1, rightPanelRight() - rightPanelLeft() - 16);
            List<FormattedCharSequence> lines = font.split(responseMessage(), textWidth);
            int textY = inputCenterY() - lines.size() * font.lineHeight / 2;
            for (FormattedCharSequence line : lines) {
                guiGraphics.centeredText(font, line, panelCenterX, textY, Colours.WHITE);
                textY += font.lineHeight;
            }

            guiGraphics.centeredText(
                    font,
                    Component.translatable("wynnrot.wynnGPT.pressEsc"),
                    panelCenterX,
                    Math.max(textY, inputCenterY() + INPUT_HEIGHT / 2) + 4,
                    Colours.WHITE);
            return;
        }

        super.extractRenderState(guiGraphics);

        guiGraphics.centeredText(
                McUtils.font(),
                Component.translatable(
                        "wynnrot.wynnGPT.greeting", McUtils.player().getName().getString()),
                panelCenterX,
                inputBox.getY() - font.lineHeight - 4,
                Colours.WHITE);

        guiGraphics.centeredText(
                McUtils.font(),
                Component.translatable("wynnrot.wynnGPT.pressEnter"),
                panelCenterX,
                inputBox.getY() + INPUT_HEIGHT + 4,
                Colours.WHITE);
    }

    @Override
    public void onClose() {
        McUtils.setScreen(previousScreen);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!awaitingResponse && event.isConfirmation()) {
            awaitingResponse = true;
            responseStartedNanos = System.nanoTime();
            responseOutcome =
                    ResponseOutcome.values()[ThreadLocalRandom.current().nextInt(ResponseOutcome.values().length)];
            setFocused(null);
            removeWidget(inputBox);
            return true;
        }

        return super.keyPressed(event);
    }

    private Component responseMessage() {
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - responseStartedNanos);

        return switch (responseOutcome) {
            case API_ERROR -> Component.translatable("wynnrot.wynnGPT.apiError");
            case TOKEN_LIMIT ->
                TOKEN_LIMIT_MESSAGES.get(
                        (int) Math.min(elapsedMs / STATUS_INTERVAL_MS, TOKEN_LIMIT_MESSAGES.size() - 1));
            case TIMEOUT ->
                elapsedMs >= TIMEOUT_MS
                        ? Component.translatable("wynnrot.wynnGPT.timeout")
                        : Component.literal(".".repeat(1 + (int) (elapsedMs / DOT_INTERVAL_MS % 3)));
        };
    }

    private int inputCenterY() {
        return (PANEL_TOP + this.height - PANEL_BOTTOM_MARGIN) / 2 + INPUT_VERTICAL_OFFSET;
    }

    private int rightPanelLeft() {
        return this.width / 4 + 6;
    }

    private int rightPanelRight() {
        return (this.width / 4) * 4 - 8;
    }

    private enum ResponseOutcome {
        TOKEN_LIMIT,
        API_ERROR,
        TIMEOUT
    }
}
