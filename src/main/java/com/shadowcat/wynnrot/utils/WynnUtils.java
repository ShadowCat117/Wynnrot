/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.utils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class WynnUtils {
    private static final String NAME_PADDING_CHARACTERS = "\uDAFC\uDC00";

    private static final List<String> MORPH_SET_NAMES = List.of(
            "Morph-Stardust",
            "Morph-Steel",
            "Morph-Iron",
            "Morph-Gold",
            "Morph-Topaz",
            "Morph-Emerald",
            "Morph-Amethyst",
            "Morph-Ruby");

    public static boolean isMorphedOut() {
        Set<String> gearNames = Stream.concat(
                        InventoryUtils.getArmourNames().stream(), InventoryUtils.getAccessoryNames().stream())
                .collect(Collectors.toSet());

        return gearNames.containsAll(MORPH_SET_NAMES);
    }

    public static String stripUnicodePadding(String original) {
        return original.replace(NAME_PADDING_CHARACTERS, "");
    }
}
