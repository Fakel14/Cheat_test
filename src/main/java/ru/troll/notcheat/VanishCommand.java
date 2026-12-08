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
 * /vanish        — стать невидимым
 * /vanish on     — стать невидимым
 * /vanish off    — снова стать видимым
 */
public class VanishCommand implements CommandExecutor, TabCompleter {

    private final TrollPlugin plugin;

    public VanishCommand(TrollPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        if (args.length == 0 || (args.length == 1 && args[0].equalsIgnoreCase("on"))) {
            if (plugin.isVanished(player)) {
                player.sendMessage("§cТы уже невидим. Чтобы вернуться: /vanish off");
                return true;
            }
            plugin.vanish(player);
            player.sendMessage("§aТы стал невидимым. Чтобы вернуться: /vanish off");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("off")) {
            if (!plugin.isVanished(player)) {
                player.sendMessage("§cТы и так видимый.");
                return true;
            }
            plugin.unvanish(player);
            player.sendMessage("§aТы снова видимый.");
            return true;
        }

        player.sendMessage("§cИспользование: /vanish [on|off]");
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> out = new ArrayList<>();
            for (String s : List.of("on", "off")) {
                if (s.startsWith(args[0].toLowerCase())) out.add(s);
            }
            return out;
        }
        return List.of();
    }
}
