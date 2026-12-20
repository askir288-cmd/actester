package com.example.actester;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

import java.util.*;

public class XRay {
    public static boolean enabled = false;
    public static final Set<Block> blocks = new HashSet<>();
    private static double oldGamma = 1.0;

    static {
        blocks.addAll(Arrays.asList(
                Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.REDSTONE_ORE,
                Blocks.LAPIS_ORE, Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE,
                Blocks.NETHER_QUARTZ_ORE, Blocks.NETHER_GOLD_ORE, Blocks.ANCIENT_DEBRIS,
                Blocks.SPAWNER, Blocks.CHEST));
    }

    public static void set(boolean on) {
        if (on == enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        enabled = on;
        if (on) {
            oldGamma = mc.options.gamma;
            mc.options.gamma = 16.0;
        } else {
            mc.options.gamma = oldGamma;
        }
        if (mc.worldRenderer != null) mc.worldRenderer.reload();
    }

    public static void scan(int radius) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld w = mc.world;
        ClientPlayerEntity p = mc.player;
        if (w == null || p == null) return;
        radius = Math.max(1, Math.min(radius, 48));

        BlockPos c = p.getBlockPos();
        Map<Block, Integer> counts = new LinkedHashMap<>();
        List<BlockPos> found = new ArrayList<>();
        BlockPos.Mutable m = new BlockPos.Mutable();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    int by = c.getY() + y;
                    if (by < 0 || by > 255) continue;
                    m.set(c.getX() + x, by, c.getZ() + z);
                    Block b = w.getBlockState(m).getBlock();
                    if (blocks.contains(b)) {
                        counts.merge(b, 1, Integer::sum);
                        found.add(m.toImmutable());
                    }
                }
            }
        }

        ACTester.msg("scan r=" + radius + ": found " + found.size() + " target blocks");
        for (Map.Entry<Block, Integer> e : counts.entrySet()) {
            ACTester.msg("  " + Registry.BLOCK.getId(e.getKey()).getPath() + ": " + e.getValue());
        }
        found.sort(Comparator.comparingDouble(pos -> pos.getSquaredDistance(c)));
        for (int i = 0; i < Math.min(8, found.size()); i++) {
            BlockPos f = found.get(i);
            ACTester.msg("  nearest: " + Registry.BLOCK.getId(w.getBlockState(f).getBlock()).getPath()
                    + " at " + f.getX() + " " + f.getY() + " " + f.getZ());
        }
    }
}
