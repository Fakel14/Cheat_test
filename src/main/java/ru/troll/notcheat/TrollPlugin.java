package ru.troll.notcheat;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * NotCheat — легальный плагин-троллинг для своего сервера.
 * 100% not cheat: только ванильные механики Paper (hidePlayer, setGlowing, GameMode.SPECTATOR).
 */
public class TrollPlugin extends JavaPlugin implements Listener {

    private final Set<UUID> vanished = new HashSet<>();
    private final Set<UUID> glowing = new HashSet<>();
    private final Map<UUID, SpectateState> spectating = new HashMap<>();

    /** Состояние игрока до включения спектатора, чтобы вернуть всё обратно. */
    public static class SpectateState {
        public final GameMode previousMode;
        public final Location previousLocation;

        public SpectateState(GameMode previousMode, Location previousLocation) {
            this.previousMode = previousMode;
            this.previousLocation = previousLocation;
        }
    }

    @Override
    public void onEnable() {
        var vanish = new VanishCommand(this);
        var inventory = new InventoryCommand(this);
        var glow = new GlowCommand(this);
        var spectate = new SpectateCommand(this);

        if (getCommand("vanish") != null) {
            getCommand("vanish").setExecutor(vanish);
            getCommand("vanish").setTabCompleter(vanish);
        }
        if (getCommand("inventory") != null) {
            getCommand("inventory").setExecutor(inventory);
            getCommand("inventory").setTabCompleter(inventory);
        }
        if (getCommand("glow") != null) {
            getCommand("glow").setExecutor(glow);
            getCommand("glow").setTabCompleter(glow);
        }
        if (getCommand("spectate") != null) {
            getCommand("spectate").setExecutor(spectate);
            getCommand("spectate").setTabCompleter(spectate);
        }

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("NotCheat включён. 100% not cheat.");
    }

    @Override
    public void onDisable() {
        // Вернуть всех в исходное состояние при выключении плагина.
        for (UUID id : new HashSet<>(vanished)) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) unvanish(p);
        }
        for (UUID id : new HashSet<>(glowing)) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) p.setGlowing(false);
        }
        glowing.clear();
        for (UUID id : new HashSet<>(spectating.keySet())) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) stopSpectate(p);
        }
    }

    // ---------- Поиск игрока по нику ----------

    public Player findPlayer(String name) {
        Player p = Bukkit.getPlayerExact(name);
        if (p != null) return p;
        return Bukkit.getPlayer(name);
    }

    // ---------- Vanish ----------

    public boolean isVanished(Player player) {
        return vanished.contains(player.getUniqueId());
    }

    public void vanish(Player player) {
        vanished.add(player.getUniqueId());
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (!other.equals(player)) {
                other.hidePlayer(this, player);
            }
        }
    }

    public void unvanish(Player player) {
        vanished.remove(player.getUniqueId());
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (!other.equals(player)) {
                other.showPlayer(this, player);
            }
        }
    }

    // ---------- Glow ----------

    public boolean isGlowing(Player player) {
        return glowing.contains(player.getUniqueId());
    }

    public void glow(Player player) {
        glowing.add(player.getUniqueId());
        player.setGlowing(true);
    }

    public void glowAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            glow(p);
        }
    }

    public void unglow(Player player) {
        glowing.remove(player.getUniqueId());
        player.setGlowing(false);
    }

    public void unglowAll() {
        for (UUID id : new HashSet<>(glowing)) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) p.setGlowing(false);
        }
        glowing.clear();
    }

    // ---------- Spectate ----------

    public boolean isSpectating(Player player) {
        return spectating.containsKey(player.getUniqueId());
    }

    /**
     * Включает спектатора. Если уже спектатит — просто телепортирует к новому игроку,
     * исходное состояние не перезаписывается.
     */
    public void startSpectate(Player viewer, Player target) {
        if (!spectating.containsKey(viewer.getUniqueId())) {
            spectating.put(viewer.getUniqueId(),
                    new SpectateState(viewer.getGameMode(), viewer.getLocation().clone()));
        }
        viewer.setGameMode(GameMode.SPECTATOR);
        if (target != null) {
            viewer.teleport(target.getLocation().clone());
        }
    }

    /** Включает спектатора на месте (без телепорта). */
    public void startSpectateHere(Player viewer) {
        if (!spectating.containsKey(viewer.getUniqueId())) {
            spectating.put(viewer.getUniqueId(),
                    new SpectateState(viewer.getGameMode(), viewer.getLocation().clone()));
        }
        viewer.setGameMode(GameMode.SPECTATOR);
    }

    public void stopSpectate(Player viewer) {
        SpectateState state = spectating.remove(viewer.getUniqueId());
        if (state == null) {
            // На всякий случай: если игрок в спектаторе, но состояния нет — вернуть в survival.
            if (viewer.getGameMode() == GameMode.SPECTATOR) {
                viewer.setGameMode(GameMode.SURVIVAL);
            }
            return;
        }
        viewer.setGameMode(state.previousMode);
        if (state.previousLocation != null) {
            viewer.teleport(state.previousLocation);
        }
    }

    // ---------- События: вход / выход ----------

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joiner = event.getPlayer();

        // Скрыть от новичка всех уже невидимых игроков.
        for (UUID id : vanished) {
            if (id.equals(joiner.getUniqueId())) continue;
            Player hidden = Bukkit.getPlayer(id);
            if (hidden != null) {
                joiner.hidePlayer(this, hidden);
            }
        }

        // Вернуть свечение, если оно было включено до выхода.
        if (glowing.contains(joiner.getUniqueId())) {
            joiner.setGlowing(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Vanish сбрасывается при выходе (чтобы после перезахода всё было честно).
        if (vanished.remove(player.getUniqueId())) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(player)) {
                    other.showPlayer(this, player);
                }
            }
        }

        // Спектатор: вернуть режим, чтобы в данных игрока не сохранился spectator.
        if (spectating.containsKey(player.getUniqueId())) {
            stopSpectate(player);
        }
    }

    // ---------- Инвентарь: защита GUI и сохранение обратно ----------

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof InventoryHolderImpl)) return;

        // Запрещаем трогать служебные слоты 41-44 (заливка).
        int rawSlot = event.getRawSlot();
        if (rawSlot >= 41 && rawSlot < top.getSize()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof InventoryHolderImpl)) return;

        for (int slot : event.getRawSlots()) {
            if (slot >= 41 && slot < top.getSize()) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof InventoryHolderImpl holder)) return;

        Player target = Bukkit.getPlayer(holder.getTargetId());
        if (target == null || !target.isOnline()) {
            // Игрок вышел, пока смотрели его инвентарь — изменения просто выбрасываем.
            return;
        }

        ItemStack[] storage = new ItemStack[36];
        for (int i = 0; i < 36; i++) {
            storage[i] = cloneOrNull(top.getItem(i));
        }
        target.getInventory().setStorageContents(storage);
        target.getInventory().setHelmet(cloneOrNull(top.getItem(36)));
        target.getInventory().setChestplate(cloneOrNull(top.getItem(37)));
        target.getInventory().setLeggings(cloneOrNull(top.getItem(38)));
        target.getInventory().setBoots(cloneOrNull(top.getItem(39)));
        target.getInventory().setItemInOffHand(cloneOrNull(top.getItem(40)));
        target.updateInventory();
    }

    static ItemStack cloneOrNull(ItemStack item) {
        return item == null ? null : item.clone();
    }
}
