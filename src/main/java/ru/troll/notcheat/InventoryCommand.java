package ru.troll.notcheat;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * /inventory <ник> — открыть инвентарь игрока: можно забирать и класть вещи.
 * Раскладка GUI (45 слотов):
 *   0-35  — основной инвентарь (36 слотов)
 *   36    — шлем
 *   37    — нагрудник
 *   38    — поножи
 *   39    — ботинки
 *   40    — вторая рука
 *   41-44 — служебная заливка (не трогать)
 *
 * Изменения сохраняются при закрытии GUI.
 */
public class InventoryCommand implements CommandExecutor, TabCompleter {

    private final TrollPlugin plugin;

    public InventoryCommand(TrollPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player viewer)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        if (args.length != 1) {
            viewer.sendMessage("§cИспользование: /inventory <ник>");
            return true;
        }

        Player target = plugin.findPlayer(args[0]);
        if (target == null) {
            viewer.sendMessage("§cИгрок не найден или не в сети: " + args[0]);
            return true;
        }
        if (target.equals(viewer)) {
            viewer.sendMessage("§cЭто твой инвентарь — он и так открывается на клавишу E.");
            return true;
        }

        NotCheatInventoryHolder holder = new NotCheatInventoryHolder(target.getUniqueId(), target.getName());
        Inventory gui = Bukkit.createInventory(holder, 45, "Инвентарь: " + target.getName());
        holder.setInventory(gui);

        ItemStack[] storage = target.getInventory().getStorageContents();
        for (int i = 0; i < 36 && i < storage.length; i++) {
            gui.setItem(i, TrollPlugin.cloneOrNull(storage[i]));
        }
        gui.setItem(36, TrollPlugin.cloneOrNull(target.getInventory().getHelmet()));
        gui.setItem(37, TrollPlugin.cloneOrNull(target.getInventory().getChestplate()));
        gui.setItem(38, TrollPlugin.cloneOrNull(target.getInventory().getLeggings()));
        gui.setItem(39, TrollPlugin.cloneOrNull(target.getInventory().getBoots()));
        gui.setItem(40, TrollPlugin.cloneOrNull(target.getInventory().getItemInOffHand()));

        ItemStack filler = fillerItem();
        for (int i = 41; i < 45; i++) {
            gui.setItem(i, filler);
        }

        viewer.openInventory(gui);
        viewer.sendMessage("§aОткрыт инвентарь игрока §e" + target.getName() + "§a. Изменения сохранятся при закрытии.");
        return true;
    }

    private ItemStack fillerItem() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            item.setItemMeta(meta);
        }
        return item;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    out.add(p.getName());
                }
            }
        }
        return out;
    }
}
