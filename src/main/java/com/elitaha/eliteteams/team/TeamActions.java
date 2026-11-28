package com.elitaha.eliteteams.team;

import com.elitaha.eliteteams.EliteTeams;
import com.elitaha.eliteteams.network.OpenTeamScreenPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

public class TeamActions {
    private TeamActions() {
    }

    private static Component prefix(String text) {
        return Component.literal("[EliteTeams] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    public static void openMenu(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new OpenTeamScreenPayload(OpenTeamScreenPayload.PANEL_MAIN));
    }

    public static void openNameInput(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new OpenTeamScreenPayload(OpenTeamScreenPayload.PANEL_CREATE));
    }

    public static void createTeam(ServerPlayer player, String rawName) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        String name = rawName == null ? "" : rawName.trim();
        if (!TeamManager.isValidName(name)) {
            player.sendSystemMessage(prefix("Invalid team name. Use 3-24 letters, numbers, spaces, hyphens or underscores."));
            return;
        }
        if (manager.getTeamOf(player.getUUID()) != null) {
            player.sendSystemMessage(prefix("You are already in a team. Use /EliteTeams leave first."));
            return;
        }
        if (manager.isNameTaken(name)) {
            player.sendSystemMessage(prefix("A team with the name \"" + name + "\" already exists."));
            return;
        }
        manager.createTeam(player.getUUID(), player.getGameProfile().getName(), name);
        player.sendSystemMessage(prefix("Team \"" + name + "\" created successfully!"));
    }

    public static void inviteByName(ServerPlayer sender, String targetName) {
        ServerPlayer target = sender.getServer().getPlayerList().getPlayerByName(targetName);
        if (target == null) {
            sender.sendSystemMessage(prefix("Player \"" + targetName + "\" is not online."));
            return;
        }
        invite(sender, target);
    }

    public static void invite(ServerPlayer sender, ServerPlayer target) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(sender.getUUID());
        if (team == null) {
            sender.sendSystemMessage(prefix("You must create a team before inviting players."));
            return;
        }
        if (!team.isOwner(sender.getUUID())) {
            sender.sendSystemMessage(prefix("Only the team owner can invite players."));
            return;
        }
        if (target.getUUID().equals(sender.getUUID())) {
            sender.sendSystemMessage(prefix("You cannot invite yourself."));
            return;
        }
        if (manager.getTeamOf(target.getUUID()) != null) {
            sender.sendSystemMessage(prefix(target.getGameProfile().getName() + " is already in a team."));
            return;
        }
        manager.setInvite(target.getUUID(), new TeamInvite(
                team.getId(),
                sender.getUUID(),
                sender.getGameProfile().getName(),
                team.getName(),
                System.currentTimeMillis()
        ));
        sender.sendSystemMessage(prefix("Join invitation sent to " + target.getGameProfile().getName() + "."));

        Component message = Component.literal("[EliteTeams] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(sender.getGameProfile().getName()).withStyle(ChatFormatting.AQUA))
                .append(Component.literal(" sent you a request to join team ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("\"" + team.getName() + "\"").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(" ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("(Click to join)").withStyle(Style.EMPTY
                        .withColor(ChatFormatting.GOLD)
                        .withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/EliteTeams join"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Join team " + team.getName())))));
        target.sendSystemMessage(message);
    }

    public static void join(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        TeamInvite invite = manager.getInvite(player.getUUID());
        if (invite == null) {
            player.sendSystemMessage(prefix("You have no pending invitation."));
            return;
        }
        manager.clearInvite(player.getUUID());
        if (manager.getTeamOf(player.getUUID()) != null) {
            player.sendSystemMessage(prefix("You are already in a team."));
            return;
        }
        Team team = manager.getTeamById(invite.teamId());
        if (team == null) {
            player.sendSystemMessage(prefix("This invitation is no longer valid."));
            return;
        }
        String playerName = player.getGameProfile().getName();
        manager.addMember(team, player.getUUID(), playerName);
        player.sendSystemMessage(prefix("You joined team \"" + team.getName() + "\"!"));
        ServerPlayer inviter = player.getServer().getPlayerList().getPlayer(invite.inviterId());
        if (inviter != null) {
            inviter.sendSystemMessage(prefix(playerName + " joined your team."));
        }
    }

    public static void leave(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(player.getUUID());
        if (team == null) {
            player.sendSystemMessage(prefix("You are not in a team."));
            return;
        }
        if (team.isOwner(player.getUUID())) {
            manager.disbandTeam(team);
            player.sendSystemMessage(prefix("You left your team. As the owner, team \"" + team.getName() + "\" was disbanded."));
            for (UUID memberId : team.getMembers()) {
                if (memberId.equals(player.getUUID())) {
                    continue;
                }
                ServerPlayer member = player.getServer().getPlayerList().getPlayer(memberId);
                if (member != null) {
                    member.sendSystemMessage(prefix("Team \"" + team.getName() + "\" was disbanded by its owner."));
                }
            }
        } else {
            manager.removeMember(team, player.getUUID());
            player.sendSystemMessage(prefix("You left team \"" + team.getName() + "\"."));
        }
    }

    public static void showTeamInfo(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(player.getUUID());
        if (team == null) {
            player.sendSystemMessage(prefix("You are not in a team yet. Create one first!"));
            return;
        }
        player.sendSystemMessage(prefix("=== Your Team ==="));
        player.sendSystemMessage(prefix("Name: " + team.getName()));
        player.sendSystemMessage(prefix("Owner: " + team.getMemberName(team.getOwnerId())));
        player.sendSystemMessage(prefix("Members (" + team.getMembers().size() + "): " + String.join(", ", team.getMemberNames())));
    }
}
