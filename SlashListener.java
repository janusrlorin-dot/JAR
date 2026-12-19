package com.example.slashsword;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SlashListener implements Listener {

    private final SlashSwordPlugin plugin;
    private final SlashSwordItem swordItem;
    private final Map<UUID, Long> lastSlash = new HashMap<>();

    public SlashListener(SlashSwordPlugin plugin, SlashSwordItem swordItem) {
        this.plugin = plugin;
        this.swordItem = swordItem;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        // Right click only, main hand only (the event fires once per hand)
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!swordItem.isSlashSword(held)) return;
        if (!player.hasPermission("slashsword.use")) return;

        // Don't hijack chests, doors, buttons etc. unless the player is sneaking
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && !player.isSneaking()
            && event.getClickedBlock() != null && event.getClickedBlock().getType().isInteractable()) {
            return;
        }

        event.setCancelled(true);

        long cooldownMs = plugin.getConfig().getLong("cooldown-ticks", 12) * 50L;
        long now = System.currentTimeMillis();
        if (now - lastSlash.getOrDefault(player.getUniqueId(), 0L) < cooldownMs) return;
        lastSlash.put(player.getUniqueId(), now);

        slash(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastSlash.remove(event.getPlayer().getUniqueId());
    }

    private void slash(Player player) {
        double range = plugin.getConfig().getDouble("range", 4.0);
        double damage = plugin.getConfig().getDouble("damage", 8.0);
        double coneAngle = plugin.getConfig().getDouble("cone-angle", 140.0);
        double knockback = plugin.getConfig().getDouble("knockback", 0.6);
        boolean hitPlayers = plugin.getConfig().getBoolean("hit-players", false);

        World world = player.getWorld();
        var eye = player.getEyeLocation();
        Vector eyeVec = eye.toVector();
        Vector look = eye.getDirection().normalize();
        double minDot = Math.cos(Math.toRadians(coneAngle / 2.0));

        player.swingMainHand();

        for (LivingEntity target : world.getNearbyLivingEntities(eye, range + 2)) {
            if (target.equals(player) || target.isDead() || target instanceof ArmorStand) continue;
            if (target instanceof Player && !hitPlayers) continue;

            // Closest point of the target's hitbox to our eyes, so big mobs count from their edge
            BoundingBox box = target.getBoundingBox();
            Vector closest = new Vector(
                Math.clamp(eyeVec.getX(), box.getMinX(), box.getMaxX()),
                Math.clamp(eyeVec.getY(), box.getMinY(), box.getMaxY()),
                Math.clamp(eyeVec.getZ(), box.getMinZ(), box.getMaxZ()));
            Vector toTarget = closest.clone().subtract(eyeVec);
            double distance = toTarget.length();
            if (distance > range) continue;

            // Must be inside the slash arc (skip the check when basically touching us)
            if (distance > 0.6 && toTarget.clone().normalize().dot(look) < minDot) continue;

            target.damage(damage, player);

            Vector push = toTarget.clone().setY(0);
            if (push.lengthSquared() > 1.0E-4) {
                push.normalize().multiply(knockback).setY(0.25);
                target.setVelocity(target.getVelocity().add(push));
            }

            Vector center = box.getCenter();
            world.spawnParticle(Particle.CRIT, center.getX(), center.getY(), center.getZ(),
                12, 0.3, 0.3, 0.3, 0.1);
        }

        // Visual arc: rings of sweep particles at the height of the player's chest
        Vector flat = look.clone().setY(0);
        if (flat.lengthSquared() < 1.0E-4) flat = new Vector(0, 0, 1);
        flat.normalize();
        for (int ring = 1; ring <= 3; ring++) {
            double dist = range * ring / 3.0;
            for (double a = -coneAngle / 2.0; a <= coneAngle / 2.0 + 0.01; a += coneAngle / 4.0) {
                Vector offset = flat.clone().rotateAroundY(Math.toRadians(a)).multiply(dist);
                world.spawnParticle(Particle.SWEEP_ATTACK,
                    player.getLocation().add(0, 1.0, 0).add(offset), 1, 0, 0, 0, 0);
            }
        }
        world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.9f);
    }
}
