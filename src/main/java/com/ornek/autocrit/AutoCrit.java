package com.ornek.autocrit;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class AutoCrit implements ClientModInitializer {
    private static boolean enabled = false;
    private static Entity target = null;
    private static int ticks = 0;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autocrit.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.autocrit"));
        ClientTickEvents.END_CLIENT_TICK.register(AutoCrit::tick);
    }

    /** Sol tik aninda cagrilir. true donerse normal vurus iptal edilir. */
    public static boolean onAttack(MinecraftClient client) {
        if (!enabled || client.player == null) return false;
        if (target != null) return true; // zaten havadayiz, dususu bekle

        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity)) return false;

        ClientPlayerEntity p = client.player;
        // Kritigin mumkun olmadigi durumlarda normal vur
        if (!p.isOnGround() || p.isTouchingWater() || p.isInLava() || p.isClimbing()
                || p.hasVehicle() || p.hasStatusEffect(StatusEffects.BLINDNESS)) return false;

        target = hit.getEntity();
        ticks = 0;
        p.jump();
        return true;
    }

    private static void tick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            target = null;
            if (client.player != null) {
                client.player.sendMessage(Text.literal("AutoCrit: " + (enabled ? "ACIK" : "KAPALI")), true);
            }
        }

        if (target == null) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null || client.currentScreen != null
                || !target.isAlive() || ++ticks > 20) {
            target = null;
            return;
        }

        // Kosarken kritik olmaz
        client.options.sprintKey.setPressed(false);
        p.setSprinting(false);

        if (ticks > 2 && p.isOnGround()) { // vuramadan yere indik
            target = null;
            return;
        }

        boolean falling = !p.isOnGround() && p.getVelocity().y < 0 && p.fallDistance > 0;
        boolean ready = p.getAttackCooldownProgress(0.5f) > 0.9f;
        boolean aiming = client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() == target;

        if (falling && ready && aiming) {
            client.interactionManager.attackEntity(p, target);
            p.swingHand(Hand.MAIN_HAND);
            target = null;
        }
    }
}
