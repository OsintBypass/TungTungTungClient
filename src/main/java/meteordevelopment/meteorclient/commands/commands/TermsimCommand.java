/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.commands.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.skyblock.terminal.sim.TermStartGUI;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class TermsimCommand extends Command {
    public TermsimCommand() {
        super("termsim", "Opens the terminal simulator.", "ts");
    }

    @Override
    public void build(LiteralArgumentBuilder<ClientSuggestionProvider> builder) {
        builder.executes(context -> {
            mc.setScreen(new TermStartGUI());
            return SINGLE_SUCCESS;
        });
    }
}
