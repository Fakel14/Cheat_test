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
 * /glow <ник>            — подсветить игрока сквозь стены
 * /glow all              — подсветить всех игроков
 * /glow off <ник>        — убрать подсветку с игрока
 * /glow off all          — убрать подсветку со всех
 */
public class GlowCommand implements CommandExecutor, TabCompleter {

    private final TrollPlugin plugin;

    public GlowCommand(TrollPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§cИспользование: /glow <ник|all> | /glow off <ник|all>");
            return true;
        }

        // /glow off ...
        if (args[0].equalsIgnoreCase("off")) {
            if (args.length != 2) {
                sender.sendMessage("§cИспользование: /glow off <ник|all>");
                return true;
            }
            if (args[1].equalsIgnoreCase("all")) {
                plugin.unglowAll();
                sender.sendMessage("§aПодсветка убрана со всех игроков.");
                return true;
            }
            Player target = plugin.findPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден или не в сети: " + args[1]);
                return true;
            }
            plugin.unglow(target);
            sender.sendMessage("§aПодсветка убрана с игрока §e" + target.getName() + "§a.");
            return true;
        }

        // /glow all — подсветить всех
        if (args.length == 1 && args[0].equalsIgnoreCase("all")) {
            plugin.glowAll();
            sender.sendMessage("§aВсе игроки подсвечены. Убрать: /glow off all");
            return true;
        }

        // /glow <ник>
        if (args.length == 1) {
            Player target = plugin.findPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден или не в сети: " + args[0]);
                return true;
            }
            plugin.glow(target);
            sender.sendMessage("§aИгрок §e" + target.getName() + " §aподсвечен. Убрать: /glow off " + target.getName());
            return true;
        }

        sender.sendMessage("§cИспользование: /glow <ник|all> | /glow off <ник|all>");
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
            if ("all".startsWith(args[0].toLowerCase())) out.add("all");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("off")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                    out.add(p.getName());
                }
            }
            if ("all".startsWith(args[1].toLowerCase())) out.add("all");
        }
        return out;
    }
}
