/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.utils.skyblock.terminal.sim;

import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.skyblock.TerminalSimulator;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.skyblock.terminal.TerminalTypes;
import meteordevelopment.meteorclient.utils.skyblock.terminal.TerminalUtils;
import meteordevelopment.meteorclient.utils.skyblock.terminal.handlers.TerminalHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static org.lwjgl.glfw.GLFW.*;

/**
 * A modern terminal simulator GUI with terminal-like appearance.
 * Inspired by Odin's terminal simulator design.
 */
public class TerminalSimulatorGUI extends Screen {
    private final TerminalTypes type;
    private TerminalHandler handler;

    private final int windowSize;
    public int leftPos, topPos;
    private int mouseOverSlot = -1;

    // Visual settings - made public for TerminalSolver access
    public double termSize = 2.0;
    public int gap = 2;
    private final Color backgroundColor = new Color(40, 40, 40, 220);
    private final Color slotBackground = new Color(60, 60, 60, 200);

    public TerminalSimulatorGUI(TerminalTypes type) {
        super(Component.literal(type.termName));
        this.type = type;
        this.windowSize = type.windowSize;
    }

    @Override
    protected void init() {
        calculatePositions();

        // Add close button
        int buttonWidth = 100;
        int buttonX = (width - buttonWidth) / 2;
        int buttonY = topPos + (int) Math.ceil((double) windowSize / 9) * ((int) (18 * termSize) + gap) + 20;
        addRenderableWidget(Button.builder(Component.literal("Close"), btn -> onClose())
            .bounds(buttonX, buttonY, buttonWidth, 20).build());

        // Initialize handler with generated items
        initializeHandler();
    }

    private void calculatePositions() {
        int cols = 9;
        int rows = (int) Math.ceil((double) windowSize / cols);

        int slotSize = (int) (18 * termSize);
        int totalWidth = cols * slotSize + (cols - 1) * gap;
        int totalHeight = rows * slotSize + (rows - 1) * gap;

        leftPos = (width - totalWidth) / 2;
        topPos = (height - totalHeight) / 2;
    }

    private void initializeHandler() {
        handler = type.createHandler(type.termName);
        if (handler != null) {
            // Generate items for this terminal type
            List<ItemStack> items = SimUtils.generateItems(type);

            // Populate the handler with the generated items
            handler.updateSlot(items, type.windowSize - 1);

            handler.openScreen();
            TerminalUtils.setCurrentTerm(handler);
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        calculatePositions();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() == GLFW_MOUSE_BUTTON_LEFT) {
            double mouseX = click.x();
            double mouseY = click.y();

            int slot = getSlotAtPosition(mouseX, mouseY);
            if (slot >= 0 && slot < windowSize && handler != null) {
                handleSlotClick(slot, click.button());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private int getSlotAtPosition(double mouseX, double mouseY) {
        int slotSize = (int) (18 * termSize);
        int cols = 9;

        // Check if mouse is within the grid bounds
        if (mouseX < leftPos || mouseY < topPos) return -1;

        int relativeX = (int) (mouseX - leftPos);
        int relativeY = (int) (mouseY - topPos);

        // Find which slot was clicked
        for (int i = 0; i < windowSize; i++) {
            int row = i / cols;
            int col = i % cols;

            int slotX = col * (slotSize + gap);
            int slotY = row * (slotSize + gap);

            if (relativeX >= slotX && relativeX < slotX + slotSize &&
                relativeY >= slotY && relativeY < slotY + slotSize) {
                return i;
            }
        }
        return -1;
    }

    private void handleSlotClick(int slot, int button) {
        if (handler != null) {
            // In simulation mode, handle the click
            int clickButton = button == GLFW_MOUSE_BUTTON_LEFT ? 0 : button;
            handler.click(slot, clickButton, true);

            // Update the handler state
            if (handler.canClick(slot, clickButton)) {
                handler.simulateClick(slot, clickButton);
            }

            // Mark as clicked
            handler.isClicked = true;

            // Update terminal utils
            TerminalUtils.handleSlotClick(slot, clickButton);
        }

        // Update PB time in simulator module
        TerminalSimulator sim = Modules.get() != null ? Modules.get().get(TerminalSimulator.class) : null;
        if (sim != null) {
            sim.onSimClick();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.key() == GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // Draw background
        drawBackground(graphics, mouseX, mouseY, delta);

        // Draw terminal frame
        drawTerminalFrame(graphics);

        // Draw slots
        drawSlots(graphics, mouseX, mouseY);

        // Draw title
        drawTitle(graphics);
    }

    private void drawBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // Semi-transparent dark background
        graphics.fill(0, 0, width, height, backgroundColor.getPacked());
    }

    private void drawTerminalFrame(GuiGraphicsExtractor graphics) {
        int slotSize = (int) (18 * termSize);
        int cols = 9;
        int rows = (int) Math.ceil((double) windowSize / cols);

        int totalWidth = cols * slotSize + (cols - 1) * gap;
        int totalHeight = rows * slotSize + (rows - 1) * gap;

        // Draw outer frame
        int pad = 12;
        int frameX = leftPos - pad;
        int frameY = topPos - pad;
        int frameWidth = totalWidth + pad * 2;
        int frameHeight = totalHeight + pad * 2;

        // Frame background
        graphics.fill(frameX, frameY, frameX + frameWidth, frameY + frameHeight, new Color(30, 30, 30, 230).getPacked());

        // Frame border
        graphics.fill(frameX, frameY, frameX + frameWidth, frameY + 1, new Color(100, 100, 100).getPacked());
        graphics.fill(frameX, frameY + frameHeight - 1, frameX + frameWidth, frameY + frameHeight, new Color(100, 100, 100).getPacked());
        graphics.fill(frameX, frameY, frameX + 1, frameY + frameHeight, new Color(100, 100, 100).getPacked());
        graphics.fill(frameX + frameWidth - 1, frameY, frameX + frameWidth, frameY + frameHeight, new Color(100, 100, 100).getPacked());
    }

    private void drawSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int slotSize = (int) (18 * termSize);
        int cols = 9;

        // Update mouse over slot
        mouseOverSlot = getSlotAtPosition(mouseX, mouseY);

        for (int i = 0; i < windowSize; i++) {
            int row = i / cols;
            int col = i % cols;

            int x = leftPos + col * (slotSize + gap);
            int y = topPos + row * (slotSize + gap);

            // Base slot color
            Color slotColor = slotBackground;

            // Highlight mouse over
            if (i == mouseOverSlot) {
                slotColor = new Color(80, 80, 80, 220);
            }

            // Apply solution color if available
            if (handler != null) {
                Color solutionColor = handler.getSlotColor(i);
                if (solutionColor != null) {
                    slotColor = solutionColor;
                }
            }

            // Draw slot background
            graphics.fill(x, y, x + slotSize, y + slotSize, slotColor.getPacked());

            // Draw slot border
            graphics.fill(x, y, x + slotSize, y + 1, new Color(70, 70, 70).getPacked());
            graphics.fill(x, y + slotSize - 1, x + slotSize, y + slotSize, new Color(70, 70, 70).getPacked());
            graphics.fill(x, y, x + 1, y + slotSize, new Color(70, 70, 70).getPacked());
            graphics.fill(x + slotSize - 1, y, x + slotSize, y + slotSize, new Color(70, 70, 70).getPacked());
        }
    }

    private void drawTitle(GuiGraphicsExtractor graphics) {
        if (mc != null && mc.font != null) {
            String title = type.termName;
            int titleWidth = mc.font.width(title);
            int titleX = (width - titleWidth) / 2;
            int titleY = topPos - 25;

            // Draw title background
            graphics.fill(titleX - 5, titleY - 2, titleX + titleWidth + 5, titleY + 12, new Color(30, 30, 30, 230).getPacked());

            // Draw title
            graphics.text(mc.font, Component.literal(title), titleX, titleY, 0xFFFFFF, false);
        }
    }

    @Override
    public void onClose() {
        TerminalUtils.isSimulating = false;
        TerminalUtils.setCurrentTerm(null);

        TerminalSimulator sim = Modules.get() != null ? Modules.get().get(TerminalSimulator.class) : null;
        if (sim != null) {
            sim.onSimScreenClose();
        }

        super.onClose();
    }

    public void fillItems(List<ItemStack> items) {
        // Not used in this implementation as we're rendering directly
    }
}
