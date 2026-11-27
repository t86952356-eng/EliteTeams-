package com.elitaha.eliteteams.menu;

import com.elitaha.eliteteams.team.TeamActions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/**
 * Anvil-based text input used for choosing a team name. All item interaction
 * is blocked: the menu only serves as a name entry widget.
 */
public class TeamAnvilMenu extends AnvilMenu {
    private static final int SLOT_INPUT = 0;
    private static final int SLOT_MATERIAL = 1;
    private static final int SLOT_RESULT = 2;

    public TeamAnvilMenu(int id, Inventory playerInventory) {
        super(id, playerInventory, ContainerLevelAccess.NULL);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= SLOT_INPUT && slotId <= SLOT_RESULT) {
            if (slotId == SLOT_RESULT && player instanceof ServerPlayer serverPlayer) {
                ItemStack result = this.getSlot(SLOT_RESULT).getItem();
                if (!result.isEmpty()) {
                    TeamActions.createTeam(serverPlayer, result.getHoverName().getString());
                }
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index == SLOT_RESULT && player instanceof ServerPlayer serverPlayer) {
            ItemStack result = this.getSlot(SLOT_RESULT).getItem();
            if (!result.isEmpty()) {
                TeamActions.createTeam(serverPlayer, result.getHoverName().getString());
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        this.getSlot(SLOT_INPUT).set(ItemStack.EMPTY);
        this.getSlot(SLOT_MATERIAL).set(ItemStack.EMPTY);
        this.getSlot(SLOT_RESULT).set(ItemStack.EMPTY);
        ItemStack carried = this.getCarried();
        if (!carried.isEmpty()) {
            this.setCarried(ItemStack.EMPTY);
            if (!player.getInventory().add(carried)) {
                player.drop(carried, false);
            }
        }
    }
}
