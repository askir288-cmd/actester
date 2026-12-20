package com.example.actester.mixin;

import com.example.actester.Keys;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(GameOptions.class)
public class GameOptionsMixin {
    @Mutable
    @Final
    @Shadow
    public KeyBinding[] keysAll;

    @Inject(method = "load", at = @At("HEAD"))
    private void actester_addKeys(CallbackInfo ci) {
        if (keysAll == null) return;
        for (KeyBinding k : keysAll) {
            if (k == Keys.SPEED) return;
        }
        KeyBinding[] n = Arrays.copyOf(keysAll, keysAll.length + Keys.ALL.length);
        System.arraycopy(Keys.ALL, 0, n, keysAll.length, Keys.ALL.length);
        keysAll = n;
    }
}
