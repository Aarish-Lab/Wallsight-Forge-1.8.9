package com.darkvenice.wallsight.gui;

import com.darkvenice.wallsight.config.WallSightConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WallSightGui extends GuiScreen {
    private final List<GuiButton> controls = new ArrayList<GuiButton>();

    @Override
    public void initGui() {
        buttonList.clear();
        controls.clear();
        int x = width / 2 - 100;
        int y = height / 4;
        add(0, x, y, "WallSight: " + state(WallSightConfig.enabled)); y += 25;
        add(1, x, y, "Players: " + state(WallSightConfig.players)); y += 25;
        add(2, x, y, "Hostile mobs: " + state(WallSightConfig.hostileMobs)); y += 25;
        add(3, x, y, "Containers: " + state(WallSightConfig.containers)); y += 25;
        add(4, x, y, "Radius: " + WallSightConfig.radius + " blocks  (- / +)"); y += 25;
        add(5, x, y, "Radius - 8"); y += 25;
        add(6, x, y, "Radius + 8"); y += 25;
        add(7, x, y, "Save and close");
    }

    private String state(boolean b) { return b ? "ON" : "OFF"; }

    private void add(int id, int x, int y, String label) {
        GuiButton button = new GuiButton(id, x, y, 200, 20, label);
        buttonList.add(button);
        controls.add(button);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0: WallSightConfig.enabled = !WallSightConfig.enabled; break;
            case 1: WallSightConfig.players = !WallSightConfig.players; break;
            case 2: WallSightConfig.hostileMobs = !WallSightConfig.hostileMobs; break;
            case 3: WallSightConfig.containers = !WallSightConfig.containers; break;
            case 5: WallSightConfig.radius = WallSightConfig.clamp(WallSightConfig.radius - 8); break;
            case 6: WallSightConfig.radius = WallSightConfig.clamp(WallSightConfig.radius + 8); break;
            case 7: WallSightConfig.save(); mc.displayGuiScreen(null); return;
        }
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "WallsSight-1.8.9-v1.0", width / 2, height / 4 - 25, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Right Shift opens this menu", width / 2, height - 24, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void onGuiClosed() {
        WallSightConfig.save();
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
