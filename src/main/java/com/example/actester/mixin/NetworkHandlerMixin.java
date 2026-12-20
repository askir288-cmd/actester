package com.example.actester.mixin;

import com.example.actester.Config;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class NetworkHandlerMixin {
    @Inject(method = "sendPacket", at = @At("HEAD"))
    private void actester_onSend(Packet<?> packet, CallbackInfo ci) {
        if (Config.nofall && packet instanceof PlayerMoveC2SPacket) {
            ((PlayerMoveC2SPacketAccessor) packet).actester_setOnGround(true);
        }
    }
}
