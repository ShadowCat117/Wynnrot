/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.data;

import com.shadowcat.wynnrot.Wynnrot;
import net.minecraft.resources.Identifier;

public record Sprite(Identifier identifier, int width, int height) {
    public static final Sprite MORPHIT_MORPHIT =
            new Sprite(Identifier.fromNamespaceAndPath(Wynnrot.MOD_ID, "textures/morphitmorphit.png"), 580, 608);
}
