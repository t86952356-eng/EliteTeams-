package com.elitaha.eliteteams.command;

import com.elitaha.eliteteams.team.TeamActions;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EliteTeamsCommand {
    private EliteTeamsCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("EliteTeams")
                .executes(context -> {
                    TeamActions.openMenu(context.getSource().getPlayerOrException());
                    return 1;
                })
                .then(Commands.literal("create")
                        .executes(context -> {
                            TeamActions.openNameInput(context.getSource().getPlayerOrException());
                            return 1;
                        })
                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                .executes(context -> {
                                    TeamActions.createTeam(
                                            context.getSource().getPlayerOrException(),
                                            StringArgumentType.getString(context, "name")
                                    );
                                    return 1;
                                })))
                .then(Commands.literal("invite")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests(EliteTeamsCommand::suggestPlayerNames)
                                .executes(context -> {
                                    TeamActions.inviteByName(
                                            context.getSource().getPlayerOrException(),
                                            StringArgumentType.getString(context, "player")
                                    );
                                    return 1;
                                })))
                .then(Commands.literal("join")
                        .executes(context -> {
                            TeamActions.join(context.getSource().getPlayerOrException());
                            return 1;
                        }))
                .then(Commands.literal("leave")
                        .executes(context -> {
                            TeamActions.leave(context.getSource().getPlayerOrException());
                            return 1;
                        }))
                .then(Commands.literal("info")
                        .executes(context -> {
                            TeamActions.showTeamInfo(context.getSource().getPlayerOrException());
                            return 1;
                        })));
    }

    /**
     * Suggests only the names of online players (the sender excluded).
     */
    private static CompletableFuture<Suggestions> suggestPlayerNames(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        ServerPlayer sender = context.getSource().getPlayer();
        String selfName = sender == null ? "" : sender.getGameProfile().getName();
        List<String> names = new ArrayList<>();
        for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
            String name = player.getGameProfile().getName();
            if (name != null && !name.equalsIgnoreCase(selfName)) {
                names.add(name);
            }
        }
        return SharedSuggestionProvider.suggest(names, builder);
    }
}
