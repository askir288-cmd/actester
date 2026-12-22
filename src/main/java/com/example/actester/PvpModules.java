package com.example.actester;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class PvpModules {
    public static boolean totem, heal;
    private static int oldSlot = -1;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null || mc.getCurrentServerEntry() == null
                || !mc.getCurrentServerEntry().address.toLowerCase().contains("blaidemc")) return;
        if (totem) autoTotem(mc);
        if (heal || oldSlot != -1) autoHeal(mc);
    }

    private static void autoTotem(MinecraftClient mc) {
        if (mc.currentScreen != null
                || mc.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) return;
        for (int i = 0; i < 36; i++) {
            if (mc.player.inventory.getStack(i).getItem() != Items.TOTEM_OF_UNDYING) continue;
            int slot = i < 9 ? 36 + i : i;
            // 40 = offhand
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                    slot, 40, SlotActionType.SWAP, mc.player);
            return;
        }
    }

    private static void autoHeal(MinecraftClient mc) {
        if (heal && mc.currentScreen == null && mc.player.getHealth() <= 12f) {
            for (int i = 0; i < 9; i++) {
                if (mc.player.inventory.getStack(i).getItem() != Items.GOLDEN_APPLE) continue;
                if (oldSlot == -1) oldSlot = mc.player.inventory.selectedSlot;
                mc.player.inventory.selectedSlot = i;
                mc.options.keyUse.setPressed(true);
                return;
            }
        }
        if (oldSlot != -1) {
            mc.options.keyUse.setPressed(false);
            mc.player.inventory.selectedSlot = oldSlot;
            oldSlot = -1;
        }
    }
}
