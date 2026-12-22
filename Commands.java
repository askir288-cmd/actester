package com.example.actester;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class Commands {
    public static boolean handle(String raw) {
        if (!raw.startsWith(".")) return false;
        String[] a = raw.substring(1).trim().split("\\s+");
        String cmd = a[0].toLowerCase();
        Double num = null;
        if (a.length > 1) {
            try { num = Double.parseDouble(a[1].replace(',', '.')); } catch (NumberFormatException ignored) {}
        }

        switch (cmd) {
            case "speed":
                if (num != null) { Config.speedMult = num; Config.speed = true; }
                else Config.speed = !Config.speed;
                ACTester.msg("speed " + Config.speed + " x" + Config.speedMult);
                return true;
            case "fly":
                if (num != null) { Config.flySpeed = num; Config.fly = true; }
                else Config.fly = !Config.fly;
                ACTester.msg("fly " + Config.fly + " speed=" + Config.flySpeed);
                return true;
            case "jitter":
                Config.flyJitter = !Config.flyJitter;
                ACTester.msg("fly jitter " + Config.flyJitter);
                return true;
            case "nofall":
                Config.nofall = !Config.nofall;
                ACTester.msg("nofall " + Config.nofall);
                return true;
            case "akb":
            case "antikb":
                Config.antiKb = !Config.antiKb;
                ACTester.msg("anti-knockback " + Config.antiKb);
                return true;
            case "timer":
                if (num != null) { Config.timerExtra = Math.max(0, num.intValue()); Config.timer = true; }
                else Config.timer = !Config.timer;
                ACTester.msg("timer " + Config.timer + " extra packets/tick=" + Config.timerExtra);
                return true;
            case "reach":
                if (num != null) Config.reachDist = num;
                ACTester.msg("reach distance = " + Config.reachDist + " (hold R to hit)");
                return true;
            case "xray": {
                String sub = a.length > 1 ? a[1].toLowerCase() : "";
                if (sub.isEmpty()) {
                    XRay.set(!XRay.enabled);
                    ACTester.msg("xray " + XRay.enabled);
                } else if (sub.equals("on") || sub.equals("off")) {
                    XRay.set(sub.equals("on"));
                    ACTester.msg("xray " + XRay.enabled);
                } else if (sub.equals("scan")) {
                    int r = 24;
                    if (a.length > 2) { try { r = Integer.parseInt(a[2]); } catch (NumberFormatException ignored) {} }
                    XRay.scan(r);
                } else if (sub.equals("list")) {
                    StringBuilder sb = new StringBuilder();
                    for (Block b : XRay.blocks) sb.append(Registry.BLOCK.getId(b).getPath()).append(' ');
                    ACTester.msg("xray blocks: " + sb);
                } else if ((sub.equals("add") || sub.equals("remove")) && a.length > 2) {
                    String id = a[2].contains(":") ? a[2] : "minecraft:" + a[2];
                    Identifier ident = Identifier.tryParse(id);
                    Block b = ident == null ? Blocks.AIR : Registry.BLOCK.get(ident);
                    if (b == Blocks.AIR) { ACTester.msg("unknown block: " + id); return true; }
                    if (sub.equals("add")) XRay.blocks.add(b); else XRay.blocks.remove(b);
                    ACTester.msg(sub + " " + id);
                    if (XRay.enabled) { XRay.set(false); XRay.set(true); }
                } else {
                    ACTester.msg(".xray [on|off] | .xray scan [r] | .xray add/remove <block> | .xray list");
                }
                return true;
            }            case "killaura":
            case "ka": {
                String sub = a.length > 1 ? a[1].toLowerCase() : "";
                if (sub.equals("players")) Config.kaPlayers = !Config.kaPlayers;
                else if (sub.equals("mobs")) Config.kaMobs = !Config.kaMobs;
                else if (sub.equals("rotate")) Config.kaRotate = !Config.kaRotate;
                else if (sub.equals("cd") && a.length > 2) {
                    try { Config.kaCooldown = (float) Math.max(0, Math.min(1, Double.parseDouble(a[2].replace(',', '.')))); }
                    catch (NumberFormatException ignored) {}
                }
                else if (num != null) { Config.kaRange = num; Config.killaura = true; }
                else Config.killaura = !Config.killaura;
                ACTester.msg("killaura " + Config.killaura + " range=" + Config.kaRange
                        + " players=" + Config.kaPlayers + " mobs=" + Config.kaMobs
                        + " rotate=" + Config.kaRotate + " cd>=" + Config.kaCooldown);
                return true;
            }
            case "totem":
                PvpModules.totem = !PvpModules.totem;
                ACTester.msg("autototem " + PvpModules.totem);
                return true;
            case "heal":
                PvpModules.heal = !PvpModules.heal;
                ACTester.msg("autoheal " + PvpModules.heal);
                return true;
            case "off":
                PvpModules.totem = PvpModules.heal = false;
                Config.speed = Config.fly = Config.nofall = Config.timer = Config.killaura = Config.antiKb = false;
                XRay.set(false);
                ACTester.msg("all off");
                return true;
            case "status":
                ACTester.msg("speed=" + Config.speed + " x" + Config.speedMult
                        + " | fly=" + Config.fly + " " + Config.flySpeed + " jitter=" + Config.flyJitter
                        + " | nofall=" + Config.nofall
                        + " | akb=" + Config.antiKb
                        + " | timer=" + Config.timer + " +" + Config.timerExtra
                        + " | reach=" + Config.reachDist);
                return true;
            case "help":
                ACTester.msg(".speed [x] .fly [v] .jitter .nofall .akb .timer [n] .reach [d] .xray .ka .totem .heal .off .status");
                ACTester.msg("Keys: V speed, G fly, N nofall, B timer, R reach hit (hold), X xray, K killaura");
                return true;
            default:
                return false;
        }
    }
}
