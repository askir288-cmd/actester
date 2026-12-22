package com.example.actester;

import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class Keys {
    public static final String CAT = "category.actester";
    public static final KeyBinding SPEED = new KeyBinding("key.actester.speed", GLFW.GLFW_KEY_V, CAT);
    public static final KeyBinding FLY = new KeyBinding("key.actester.fly", GLFW.GLFW_KEY_G, CAT);
    public static final KeyBinding NOFALL = new KeyBinding("key.actester.nofall", GLFW.GLFW_KEY_N, CAT);
    public static final KeyBinding TIMER = new KeyBinding("key.actester.timer", GLFW.GLFW_KEY_B, CAT);
    public static final KeyBinding REACH = new KeyBinding("key.actester.reach", GLFW.GLFW_KEY_R, CAT);
    public static final KeyBinding XRAY = new KeyBinding("key.actester.xray", GLFW.GLFW_KEY_X, CAT);
    public static final KeyBinding AURA = new KeyBinding("key.actester.killaura", GLFW.GLFW_KEY_K, CAT);

    public static final KeyBinding MENU = new KeyBinding("key.actester.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, CAT);

    public static final KeyBinding[] ALL = {SPEED, FLY, NOFALL, TIMER, REACH, XRAY, AURA, MENU};
}
