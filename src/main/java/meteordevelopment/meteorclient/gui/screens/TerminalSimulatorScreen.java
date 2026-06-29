/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.screens;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.skyblock.TerminalSimulator;
import meteordevelopment.meteorclient.utils.skyblock.terminal.TerminalTypes;
import meteordevelopment.meteorclient.utils.skyblock.terminal.TerminalUtils;
import meteordevelopment.meteorclient.utils.skyblock.terminal.sim.SimUtils;
import meteordevelopment.meteorclient.utils.skyblock.terminal.sim.TermSimGUI;
import net.minecraft.network.chat.Component;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class TerminalSimulatorScreen extends WindowScreen {
    public TerminalSimulatorScreen(GuiTheme theme) {
        super(theme, "Terminal Simulator");
    }

    @Override
    public void initWidgets() {
        WTable table = add(theme.table()).expandX().widget();
        table.add(theme.label("Terminal Simulator")).expandX();
        table.row();

        for (TerminalTypes type : TerminalTypes.values()) {
            WButton button = table.add(theme.button(getDisplayName(type))).expandX().widget();
            button.action = () -> openTerminal(type);
            table.row();
        }

        WButton closeButton = table.add(theme.button("Close")).expandX().widget();
        closeButton.action = this::onClose;
    }

    private String getDisplayName(TerminalTypes type) {
        return switch (type) {
            case PANES -> "Correct all the panes!";
            case RUBIX -> "Change all to same color!";
            case NUMBERS -> "Click in order!";
            case STARTS_WITH -> "What starts with?";
            case SELECT -> "Select all the items!";
            case MELODY -> "Click the button on time!";
        };
    }

    private void openTerminal(TerminalTypes type) {
        TermSimGUI gui = new TermSimGUI(type.windowSize, Component.literal(type.termName));
        gui.fillItems(SimUtils.generateItems(type));

        TerminalSimulator sim = Modules.get().get(TerminalSimulator.class);
        if (sim != null) {
            sim.onSimScreenOpen();
        }
        TerminalUtils.isSimulating = true;

        mc.setScreen(gui);
    }
}
