package com.example.slashsword;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

/** Builds the sword and recognizes it again later via a PDC tag. */
public final class SlashSwordItem {

    private final NamespacedKey key;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public SlashSwordItem(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "slash_sword");
    }

    public ItemStack create() {
        ItemStack stack = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = stack.getItemMeta();

        // <!italic> turns off the default italic on custom names and lore
        meta.displayName(mm.deserialize("<!italic><gradient:#ff4d4d:#ffb347><bold>Stormcleaver</bold></gradient>"));
        meta.lore(List.of(
            mm.deserialize("<!italic><gray>A blade that cuts the air itself."),
            mm.deserialize(""),
            mm.deserialize("<!italic><yellow>Right Click: <white>Slash everything in front of you")
        ));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        stack.setItemMeta(meta);
        return stack;
    }

    public boolean isSlashSword(ItemStack stack) {
        if (stack == null || stack.getType() != Material.NETHERITE_SWORD || !stack.hasItemMeta()) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }
}
