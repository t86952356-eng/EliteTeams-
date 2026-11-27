package com.elitaha.eliteteams.command;

import com.elitaha.eliteteams.team.TeamActions;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

public class EliteTeamsCommand {
    private EliteTeamsCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("eliteteams")
                .executes(context -> {
                    TeamActions.openMenu(context.getSource().getPlayerOrException());
                    return 1;
                })
                .then(Commands.literal("create")
                        .executes(context -> {
                            TeamActions.openMenu(context.getSource().getPlayerOrException());
                            return 1;
                        })
                        .then(Commands.argument("name", StringArgumentType.string())
                                .executes(context -> {
                                    TeamActions.createTeam(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "name"));
                                    return 1;
                                })))
                .then(Commands.literal("invite")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> {
                                    TeamActions.invite(
                                            context.getSource().getPlayerOrException(),
                                            EntityArgument.getPlayer(context, "player")
                                    );
                                    return 1;
                                })))
                .then(Commands.literal("leave")
                        .executes(context -> {
                            TeamActions.leave(context.getSource().getPlayerOrException());
                            return 1;
                        }))
                .then(Commands.literal("join")
                        .executes(context -> {
                            TeamActions.join(context.getSource().getPlayerOrException());
                            return 1;
                        })));
    }
}
