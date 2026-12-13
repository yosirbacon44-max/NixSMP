
package me.sebby.powersmp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Random;

public class PowerSMP extends JavaPlugin implements Listener {

    private final Random random = new Random();
    private NamespacedKey weaponKey;

    private final String[] powers = {
        "Sword", "Axe", "Spear", "Mace"
    };

    @Override
    public void onEnable() {
        weaponKey = new NamespacedKey(this, "power_weapon");

        Bukkit.getPluginManager().registerEvents(this, this);

        getLogger().info("NixSMP Powers enabled!");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        String path = "players." + player.getUniqueId();

        if (!getConfig().contains(path + ".power")) {

            String power = powers[random.nextInt(powers.length)];

            getConfig().set(path + ".power", power);
            getConfig().set(path + ".level", 1);

            saveConfig();

            giveWeapon(player, power);

            player.sendMessage(ChatColor.GOLD + "YOUR RANDOM POWER: "
                    + ChatColor.YELLOW + power);

            player.sendMessage(ChatColor.GREEN + "Damage Level: 1");

        } else {

            String power = getConfig().getString(path + ".power");

            if (!hasPowerWeapon(player, power)) {
                giveWeapon(player, power);
            }

            player.sendMessage(ChatColor.GOLD + "Your Power: "
                    + ChatColor.YELLOW + power);
        }
    }

    private Material getWeapon(String power) {

        switch (power) {
            case "Sword": return Material.WOODEN_SWORD;
            case "Axe": return Material.WOODEN_AXE;
            case "Spear": return Material.WOODEN_SPEAR;
            case "Mace": return Material.MACE;
            default: return Material.STICK;
        }
    }

    private void giveWeapon(Player player, String power) {

        ItemStack weapon = new ItemStack(getWeapon(power));
        ItemMeta meta = weapon.getItemMeta();

        meta.setDisplayName(ChatColor.GOLD + power + " Power");

        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "NixSMP Special Weapon",
                ChatColor.YELLOW + "Damage Level: " + getLevel(player)
        ));

        meta.getPersistentDataContainer().set(
                weaponKey,
                PersistentDataType.STRING,
                power
        );

        weapon.setItemMeta(meta);
        player.getInventory().addItem(weapon);
    }

    private boolean hasPowerWeapon(Player player, String power) {

        for (ItemStack item : player.getInventory().getContents()) {

            if (item == null || !item.hasItemMeta()) continue;

            String stored = item.getItemMeta()
                    .getPersistentDataContainer()
                    .get(weaponKey, PersistentDataType.STRING);

            if (power.equals(stored)) return true;
        }

        return false;
    }

    private int getLevel(Player player) {
        return getConfig().getInt(
                "players." + player.getUniqueId() + ".level", 1
        );
    }

    @EventHandler
    public void onKill(PlayerDeathEvent event) {

        Player killer = event.getEntity().getKiller();

        if (killer == null) return;

        int level = getLevel(killer);

        if (level >= 10) {
            killer.sendMessage(ChatColor.RED + "MAXIMUM DAMAGE REACHED!");
            return;
        }

        level++;

        getConfig().set(
                "players." + killer.getUniqueId() + ".level",
                level
        );

        saveConfig();

        killer.sendMessage(ChatColor.GOLD + "POWER UPGRADED!");
        killer.sendMessage(ChatColor.GREEN + "Damage Level: "
                + ChatColor.YELLOW + level);

        updateWeapon(killer);
    }

    private void updateWeapon(Player player) {

        String power = getConfig().getString(
                "players." + player.getUniqueId() + ".power"
        );

        int level = getLevel(player);

        for (ItemStack item : player.getInventory().getContents()) {

            if (item == null || !item.hasItemMeta()) continue;

            String stored = item.getItemMeta()
                    .getPersistentDataContainer()
                    .get(weaponKey, PersistentDataType.STRING);

            if (!power.equals(stored)) continue;

            ItemMeta meta = item.getItemMeta();

            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "NixSMP Special Weapon",
                    ChatColor.YELLOW + "Damage Level: " + level
            ));

            item.setItemMeta(meta);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getDamager();

        ItemStack weapon = player.getInventory().getItemInMainHand();

        if (!weapon.hasItemMeta()) return;

        String stored = weapon.getItemMeta()
                .getPersistentDataContainer()
                .get(weaponKey, PersistentDataType.STRING);

        if (stored == null) return;

        String power = getConfig().getString(
                "players." + player.getUniqueId() + ".power"
        );

        if (!stored.equals(power)) return;

        event.setDamage(getLevel(player));
    }
}
