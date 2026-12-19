package com.example.slashsword;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class SlashSwordPlugin extends JavaPlugin {

    private SlashSwordItem swordItem;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        swordItem = new SlashSwordItem(this);
        getServer().getPluginManager().registerEvents(new SlashListener(this, swordItem), this);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands commands = event.registrar();
            commands.register(
                Commands.literal("slashsword")
                    .requires(src -> src.getSender().hasPermission("slashsword.give"))
                    .executes(ctx -> {
                        if (ctx.getSource().getSender() instanceof Player player) {
                            ItemStack sword = swordItem.create();
                            // Anything that doesn't fit in the inventory is dropped at your feet
                            player.getInventory().addItem(sword).values().forEach(
                                left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
                            player.sendRichMessage("<gold>You received the <red>Stormcleaver</red>!");
                        } else {
                            ctx.getSource().getSender().sendMessage(
                                Component.text("Only players can receive the sword.", NamedTextColor.RED));
                        }
                        return Command.SINGLE_SUCCESS;
                    })
                    .then(Commands.literal("reload")
                        .executes(ctx -> {
                            reloadConfig();
                            ctx.getSource().getSender().sendMessage(
                                Component.text("SlashSword config reloaded.", NamedTextColor.GREEN));
                            return Command.SINGLE_SUCCESS;
                        }))
                    .build(),
                "Gives you the Stormcleaver sword",
                List.of("stormcleaver")
            );
        });
    }
}
