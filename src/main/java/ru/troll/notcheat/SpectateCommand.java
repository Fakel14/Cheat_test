package ru.troll.notcheat;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * /spectate <ник> — режим спектатора + телепорт к игроку
 * /spectate       — режим спектатора на месте
 * /spectate off   — вернуться в прежний режим и на прежнее место
 */
public class SpectateCommand implements CommandExecutor, TabCompleter {

    private final TrollPlugin plugin;

    public SpectateCommand(TrollPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("off")) {
            if (!plugin.isSpectating(player)) {
                player.sendMessage("§cТы сейчас не в режиме спектатора от плагина.");
                return true;
            }
            plugin.stopSpectate(player);
            player.sendMessage("§aРежим спектатора выключен.");
            return true;
        }

        if (args.length == 0) {
            if (plugin.isSpectating(player)) {
                player.sendMessage("§cТы уже в режиме спектатора. Чтобы выйти: /spectate off");
                return true;
            }
            plugin.startSpectateHere(player);
            player.sendMessage("§aРежим спектатора включён. Чтобы выйти: /spectate off");
            return true;
        }

        if (args.length == 1) {
            Player target = plugin.findPlayer(args[0]);
            if (target == null) {
                player.sendMessage("§cИгрок не найден или не в сети: " + args[0]);
                return true;
            }
            if (target.equals(player)) {
                player.sendMessage("§cНельзя спектатить самого себя. Используй /spectate без ника.");
                return true;
            }
            plugin.startSpectate(player, target);
            player.sendMessage("§aТы теперь спектатишь игрока §e" + target.getName() + "§a. Чтобы выйти: /spectate off");
            return true;
        }

        player.sendMessage("§cИспользование: /spectate <ник> | /spectate off");
        return true;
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
            if ("off".startsWith(args[0].toLowerCase())) out.add("off");
        }
        return out;
    }
}
