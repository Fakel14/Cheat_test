package ru.troll.notcheat;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

/** Держатель GUI инвентаря: хранит, чей инвентарь мы сейчас смотрим. */
public class NotCheatInventoryHolder implements InventoryHolder {

    private final UUID targetId;
    private final String targetName;
    private Inventory inventory;

    public NotCheatInventoryHolder(UUID targetId, String targetName) {
        this.targetId = targetId;
        this.targetName = targetName;
    }

    public UUID getTargetId() {
        return targetId;
    }

    public String getTargetName() {
        return targetName;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}
