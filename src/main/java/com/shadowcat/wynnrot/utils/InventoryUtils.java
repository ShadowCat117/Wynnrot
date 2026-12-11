/*
 * Copyright © 2026 ShadowCat
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.shadowcat.wynnrot.utils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class InventoryUtils {
    private static final List<Integer> ACCESSORY_SLOTS = List.of(9, 10, 11, 12);

    public static List<String> getArmourNames() {
        return getArmourItems().stream()
                .map(ItemStack::getHoverName)
                .map(component -> WynnUtils.stripUnicodePadding(component.getString()))
                .toList();
    }

    public static List<String> getAccessoryNames() {
        return getAccessoryItems().stream()
                .map(ItemStack::getHoverName)
                .map(component -> WynnUtils.stripUnicodePadding(component.getString()))
                .toList();
    }

    public static List<ItemStack> getArmourItems() {
        List<ItemStack> armour = new ArrayList<>();

        for (EquipmentSlot slot : Inventory.EQUIPMENT_SLOT_MAPPING.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                armour.add(McUtils.player().getInventory().getItem(slot.getIndex(36)));
            }
        }

        return armour;
    }

    public static List<ItemStack> getAccessoryItems() {
        List<ItemStack> accessories = new ArrayList<>();

        for (int slot : ACCESSORY_SLOTS) {
            accessories.add(McUtils.player().getInventory().getItem(slot));
        }

        return accessories;
    }
}
