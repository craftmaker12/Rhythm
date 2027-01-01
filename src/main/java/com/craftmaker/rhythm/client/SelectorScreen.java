package com.craftmaker.rhythm.client;

import com.craftmaker.rhythm.Morphs;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class SelectorScreen extends Screen {
    public SelectorScreen() {
        super(Component.literal("Beat Radio"));
    }

    @Override
    protected void init() {
        List<String> names = new ArrayList<>(Morphs.NAMES);
        names.add("none");
        int y = height / 2 - 66;
        for (String name : names) {
            String label = name.equals("none") ? "Human" : name.replace('_', ' ').toUpperCase(java.util.Locale.ROOT);
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                var buf = PacketByteBufs.create();
                buf.writeUtf(name);
                ClientPlayNetworking.send(Morphs.REQUEST, buf);
                onClose();
            }).bounds(width / 2 - 80, y, 160, 22).build());
            y += 26;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 82, 0xFFCC44);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
