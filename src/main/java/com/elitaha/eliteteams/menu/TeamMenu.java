package com.elitaha.eliteteams.menu;

import com.elitaha.eliteteams.EliteTeams;
import com.elitaha.eliteteams.team.Team;
import com.elitaha.eliteteams.team.TeamActions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public class TeamMenu extends AbstractContainerMenu {
    public static final int CONTAINER_SIZE = 54;
    private static final int SLOT_INFO = 4;
    private static final int SLOT_CREATE = 20;
    private static final int SLOT_MY_TEAM = 22;
    private static final int SLOT_INVITE = 24;
    private static final int SLOT_LEAVE = 40;
    private static final int SLOT_CLOSE = 49;

    /**
     * Client-side constructor used by the menu type factory.
     */
    public TeamMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, new SimpleContainer(CONTAINER_SIZE));
    }

    public TeamMenu(int id, Inventory playerInventory, Container container) {
        super(ModMenus.TEAM_MENU.get(), id);
        for (int i = 0; i < CONTAINER_SIZE; i++) {
            this.addSlot(new FixedSlot(container, i, 8 + (i % 9) * 18, 18 + (i / 9) * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 139 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 197));
        }
    }

    public static TeamMenu createServerMenu(int id, Inventory playerInventory, ServerPlayer player) {
        SimpleContainer container = new SimpleContainer(CONTAINER_SIZE);
        Team team = null;
        if (EliteTeams.getTeamManager() != null) {
            team = EliteTeams.getTeamManager().getTeamOf(player.getUUID());
        }
        fill(container, team);
        return new TeamMenu(id, playerInventory, container);
    }

    private static void fill(Container container, Team team) {
        ItemStack filler = named(Items.GRAY_STAINED_GLASS_PANE, ChatFormatting.DARK_GRAY, " ", List.of());
        for (int i = 0; i < CONTAINER_SIZE; i++) {
            container.setItem(i, filler);
        }
        container.setItem(SLOT_INFO, infoItem(team));
        container.setItem(SLOT_CREATE, named(Items.NETHER_STAR, ChatFormatting.GREEN, "Create Team",
                List.of("Click to create a new team", "You will type the team name")));
        container.setItem(SLOT_MY_TEAM, named(Items.PLAYER_HEAD, ChatFormatting.AQUA, "My Team",
                List.of("View your team info")));
        container.setItem(SLOT_INVITE, named(Items.WRITABLE_BOOK, ChatFormatting.YELLOW, "Invite Player",
                List.of("Invite players with:", "/eliteteams invite <player>")));
        container.setItem(SLOT_LEAVE, named(Items.RED_DYE, ChatFormatting.RED, "Leave Team",
                List.of("Leave your current team")));
        container.setItem(SLOT_CLOSE, named(Items.BARRIER, ChatFormatting.RED, "Close", List.of()));
    }

    private static ItemStack named(Item item, ChatFormatting color, String name, List<String> lore) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.ITEM_NAME, Component.literal(name).withStyle(color));
        if (!lore.isEmpty()) {
            List<Component> lines = new ArrayList<>();
            for (String line : lore) {
                lines.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
            }
            stack.set(DataComponents.LORE, new ItemLore(lines));
        }
        return stack;
    }

    private static ItemStack infoItem(Team team) {
        List<String> lore;
        if (team == null) {
            lore = List.of("You are not in a team yet", "Create one with Create Team");
        } else {
            lore = List.of(
                    "Team: " + team.getName(),
                    "Owner: " + team.getMemberName(team.getOwnerId()),
                    "Members: " + team.getMembers().size()
            );
        }
        return named(Items.BOOK, ChatFormatting.GOLD, "EliteTeams", lore);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < CONTAINER_SIZE) {
            if (player instanceof ServerPlayer serverPlayer) {
                handleAction(serverPlayer, slotId);
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    private void handleAction(ServerPlayer player, int slotId) {
        switch (slotId) {
            case SLOT_CREATE -> TeamActions.openNameInput(player);
            case SLOT_MY_TEAM -> TeamActions.showTeamInfo(player);
            case SLOT_INVITE -> TeamActions.showInviteHelp(player);
            case SLOT_LEAVE -> {
                player.closeContainer();
                TeamActions.leave(player);
            }
            case SLOT_CLOSE -> player.closeContainer();
            default -> {
            }
        }
    }

    @Override
    public void removed(Player player) {
        ItemStack carried = this.getCarried();
        if (!carried.isEmpty()) {
            this.setCarried(ItemStack.EMPTY);
            if (!player.getInventory().add(carried)) {
                player.drop(carried, false);
            }
        }
    }

    static class FixedSlot extends Slot {
        FixedSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
