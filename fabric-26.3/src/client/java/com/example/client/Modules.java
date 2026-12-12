package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** Client-side movement options. Servers may enforce their own movement rules. */
public final class Modules {
    public enum Module {
        HUD("Hud", 2, "Show client overlay"),
        AUTO_SPRINT("AutoSprint", 1, "Sprint when moving forward"),
        NO_SLOW("NoSlow", 1, "Keep movement speed while using items"),
        FLIGHT("Flight", 1, "Fly with jump and sneak"),
        SPEED("Speed", 1, "Increase horizontal movement"),
        VELOCITY("Velocity", 0, "Ignore server velocity for your player");
        public final String label, description;
        public final int category;
        public boolean enabled;
        Module(String label, int category, String description) {
            this.label = label; this.category = category; this.description = description;
        }
    }
    private Modules() {}

    public static void tick(Minecraft client) {
        LocalPlayer p = client.player;
        if (p == null || p.input == null) return;
        Input keys = p.input.keyPresses;
        if (Module.AUTO_SPRINT.enabled && keys.forward() && !keys.shift() && !p.isUsingItem()) p.setSprinting(true);
        Vec3 velocity = p.getDeltaMovement();
        if (Module.FLIGHT.enabled) {
            double vertical = (keys.jump() ? 0.35 : 0) - (keys.shift() ? 0.35 : 0);
            Vec2 move = p.input.getMoveVector();
            double yaw = Math.toRadians(p.getYRot());
            double sideways = move.x, forward = move.y;
            double x = (sideways * Math.cos(yaw) - forward * Math.sin(yaw)) * 0.35;
            double z = (forward * Math.cos(yaw) + sideways * Math.sin(yaw)) * 0.35;
            p.setDeltaMovement(x, vertical, z);
        } else if (Module.SPEED.enabled && p.onGround() && !p.isInWater() && (keys.forward() || keys.backward() || keys.left() || keys.right())) {
            p.setDeltaMovement(velocity.x * 1.25, velocity.y, velocity.z * 1.25);
        }
    }
}
