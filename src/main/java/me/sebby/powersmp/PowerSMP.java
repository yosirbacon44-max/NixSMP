
package me.sebby.powersmp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class PowerSMP extends JavaPlugin implements Listener {

    private final Random random = new Random();

    private final String[] powers = {
        "Sword", "Axe", "Spear", "Mace",
        "Trident", "Scythe", "Crossbow",
        "Dagger", "Staff", "Greatsword"
    };

    private String path(Player player) {
        return "players." + player.getUniqueId();
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("NixSMP V2 enabled!");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        String p = path(player);

        if (!getConfig().contains(p + ".power")) {
            getConfig().set(p + ".power",
                powers[random.nextInt(powers.length)]);
            getConfig().set(p + ".level", 1);
            getConfig().set(p + ".kills", 0);
            getConfig().set(p + ".deaths", 0);
            saveConfig();
        }

        if (!getConfig().contains(p + ".kills")) {
            getConfig().set(p + ".kills", 0);
        }

        if (!getConfig().contains(p + ".deaths")) {
            getConfig().set(p + ".deaths", 0);
        }

        saveConfig();

        player.sendMessage(ChatColor.GOLD +
            "Welcome to NixSMP V2!");

        player.sendMessage(ChatColor.YELLOW +
            "Your power: " +
            getConfig().getString(p + ".power"));
    }

    private int getStat(Player player, String stat) {
        return getConfig().getInt(path(player) + "." + stat);
    }

    private void giveItem(Inventory inv, int slot,
                          Material material, String name,
                          List<String> lore) {

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(ChatColor.GOLD + name);
        meta.setLore(lore);

        item.setItemMeta(meta);
        inv.setItem(slot, item);
    }

    private void openProfile(Player player) {

        Inventory inv = Bukkit.createInventory(
            null, 27,
            ChatColor.DARK_PURPLE + "NixSMP Profile"
        );

        String power = getConfig().getString(
            path(player) + ".power");

        int level = getStat(player, "level");

        giveItem(inv, 10, Material.NETHER_STAR,
            "Your Power",
            Arrays.asList(
                ChatColor.GRAY + "Power: " + power,
                ChatColor.GRAY + "Level: " + level
            ));

        giveItem(inv, 12, Material.IRON_SWORD,
            "Your Statistics",
            Arrays.asList(
                ChatColor.GRAY + "Kills: " + getStat(player, "kills"),
                ChatColor.GRAY + "Deaths: " + getStat(player, "deaths")
            ));

        giveItem(inv, 14, Material.EXPERIENCE_BOTTLE,
            "Progression",
            Arrays.asList(
                ChatColor.GRAY + "Damage level: " + level,
                ChatColor.GRAY + "Maximum level: 10"
            ));

        giveItem(inv, 16, Material.BOOK,
            "NixSMP Information",
            Collections.singletonList(
                ChatColor.GRAY + "Welcome to NixSMP V2!"
            ));

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(
            ChatColor.DARK_PURPLE + "NixSMP Profile")) {

            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onKill(PlayerDeathEvent event) {

        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        String victimPath = path(victim);

        getConfig().set(victimPath + ".deaths",
            getStat(victim, "deaths") + 1);

        if (killer != null) {
            String killerPath = path(killer);

            getConfig().set(killerPath + ".kills",
                getStat(killer, "kills") + 1);

            int level = getStat(killer, "level");

            if (level < 10) {
                getConfig().set(killerPath + ".level", level + 1);

                killer.sendMessage(ChatColor.GOLD +
                    "POWER LEVEL UP! " +
                    ChatColor.YELLOW + (level + 1));
            }
        }

        saveConfig();
    }

    private void showTop(CommandSender sender) {

        sender.sendMessage(ChatColor.GOLD +
            "===== NixSMP TOP PLAYERS =====");

        List<String> entries = new ArrayList<>();

        for (String uuid : getConfig().getConfigurationSection(
            "players").getKeys(false)) {

            int kills = getConfig().getInt(
                "players." + uuid + ".kills");

            entries.add(kills + ":" + uuid);
        }

        entries.sort((a, b) ->
            Integer.compare(
                Integer.parseInt(b.split(":")[0]),
                Integer.parseInt(a.split(":")[0])
            )
        );

        for (int i = 0; i < Math.min(10, entries.size()); i++) {

            String[] parts = entries.get(i).split(":");

            OfflinePlayer target =
                Bukkit.getOfflinePlayer(UUID.fromString(parts[1]));

            sender.sendMessage(
                ChatColor.YELLOW + "#" + (i + 1) +
                " " + target.getName() +
                " - " + parts[0] + " kills"
            );
        }
    }

    @Override
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {

        if (!command.getName().equalsIgnoreCase("power")) {
            return false;
        }

        if (args.length == 0) {

            if (sender instanceof Player) {
                openProfile((Player) sender);
            } else {
                sender.sendMessage("Use /power stats or /power top");
            }

            return true;
        }

        if (args[0].equalsIgnoreCase("stats")) {

            if (!(sender instanceof Player)) return true;

            Player player = (Player) sender;

            sender.sendMessage(ChatColor.GOLD + "===== YOUR STATS =====");
            sender.sendMessage(ChatColor.YELLOW + "Power: " +
                getConfig().getString(path(player) + ".power"));
            sender.sendMessage(ChatColor.YELLOW + "Level: " +
                getStat(player, "level"));
            sender.sendMessage(ChatColor.YELLOW + "Kills: " +
                getStat(player, "kills"));
            sender.sendMessage(ChatColor.YELLOW + "Deaths: " +
                getStat(player, "deaths"));

            return true;
        }

        if (args[0].equalsIgnoreCase("top")) {
            showTop(sender);
            return true;
        }

        if (!sender.hasPermission("nixsmp.admin")) {
            sender.sendMessage(ChatColor.RED + "No permission!");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "Config reloaded!");
            return true;
        }

        if (args[0].equalsIgnoreCase("reroll") &&
            args.length >= 2) {

            Player target = Bukkit.getPlayerExact(args[1]);

            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player not online!");
                return true;
            }

            String newPower = powers[random.nextInt(powers.length)];

            getConfig().set(path(target) + ".power", newPower);
            saveConfig();

            target.sendMessage(ChatColor.GOLD +
                "Your power was changed to " + newPower);

            sender.sendMessage(ChatColor.GREEN +
                "Power changed!");

            return true;
        }

        if (args[0].equalsIgnoreCase("setlevel") &&
            args.length >= 3) {

            Player target = Bukkit.getPlayerExact(args[1]);

            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player not online!");
                return true;
            }

            int level;

            try {
                level = Integer.parseInt(args[2]);
            } catch (NumberFormatException ex) {
                sender.sendMessage(ChatColor.RED + "Invalid level!");
                return true;
            }

            if (level < 1 || level > 10) {
                sender.sendMessage(ChatColor.RED + "Level must be 1-10!");
                return true;
            }

            getConfig().set(path(target) + ".level", level);
            saveConfig();

            sender.sendMessage(ChatColor.GREEN + "Level updated!");
            return true;
        }

        if (args[0].equalsIgnoreCase("reset") &&
            args.length >= 2) {

            Player target = Bukkit.getPlayerExact(args[1]);

            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player not online!");
                return true;
            }

            getConfig().set(path(target) + ".power",
                powers[random.nextInt(powers.length)]);
            getConfig().set(path(target) + ".level", 1);
            getConfig().set(path(target) + ".kills", 0);
            getConfig().set(path(target) + ".deaths", 0);

            saveConfig();

            sender.sendMessage(ChatColor.GREEN + "Player reset!");
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW +
            "/power, /power stats, /power top");
        sender.sendMessage(ChatColor.YELLOW +
            "/power reroll, /power reset, /power setlevel");
        sender.sendMessage(ChatColor.YELLOW +
            "/power reload");

        return true;
    }
}
