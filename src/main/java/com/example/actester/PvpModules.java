package com.example.actester;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class PvpModules {
    public static boolean totem, heal;
    private static int oldSlot = -1;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null || mc.getCurrentServerEntry() == null
                || !mc.getCurrentServerEntry().address.toLowerCase().contains()) return;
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
        if (heal && mc.currentScreen == null) {
            boolean lowHp = mc.player.getHealth() <= 12f;
            boolean hungry = mc.player.getHungerManager().getFoodLevel() <= 14;
            int slot = -1;
            for (int i = 0; i < 9; i++) {
                Item item = mc.player.inventory.getStack(i).getItem();
                boolean apple = item == Items.GOLDEN_APPLE || item == Items.ENCHANTED_GOLDEN_APPLE;
                if (lowHp && apple) { slot = i; break; }
                if (hungry && slot == -1 && item.isFood() && !apple && !isBadFood(item)) slot = i;
            }
            if (slot != -1) {
                if (oldSlot == -1) oldSlot = mc.player.inventory.selectedSlot;
                mc.player.inventory.selectedSlot = slot;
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

    private static boolean isBadFood(Item item) {
        return item == Items.ROTTEN_FLESH || item == Items.SPIDER_EYE
                || item == Items.PUFFERFISH || item == Items.POISONOUS_POTATO
                || item == Items.CHORUS_FRUIT || item == Items.CHICKEN
                || item == Items.SUSPICIOUS_STEW;
    }
}
