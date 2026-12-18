package com.nethpotsetcalma;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private final ModConfig config;
    private TextFieldWidget targetPlayerField;

    public SettingsScreen(Screen parent, ModConfig config) {
        super(Text.literal("NethpotSetCalma Ayarlar"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 75;
        int w = 220;
        int h = 20;

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Filigran: " + (config.watermark ? "AÇIK" : "KAPALI")),
            btn -> {
                config.watermark = !config.watermark;
                btn.setMessage(Text.literal("Filigran: " + (config.watermark ? "AÇIK" : "KAPALI")));
            }
        ).dimensions(centerX - w / 2, startY, w, h).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Set Çalma: " + (config.setCalma ? "AÇIK" : "KAPALI")),
            btn -> {
                config.setCalma = !config.setCalma;
                btn.setMessage(Text.literal("Set Çalma: " + (config.setCalma ? "AÇIK" : "KAPALI")));
            }
        ).dimensions(centerX - w / 2, startY + 26, w, h).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Oto Ayrıl: " + (config.otoAyril ? "AÇIK" : "KAPALI")),
            btn -> {
                config.otoAyril = !config.otoAyril;
                btn.setMessage(Text.literal("Oto Ayrıl: " + (config.otoAyril ? "AÇIK" : "KAPALI")));
            }
        ).dimensions(centerX - w / 2, startY + 52, w, h).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Oto Spawn: " + (config.otoSpawn ? "AÇIK" : "KAPALI")),
            btn -> {
                config.otoSpawn = !config.otoSpawn;
                btn.setMessage(Text.literal("Oto Spawn: " + (config.otoSpawn ? "AÇIK" : "KAPALI")));
            }
        ).dimensions(centerX - w / 2, startY + 78, w, h).build());

        targetPlayerField = new TextFieldWidget(this.textRenderer, centerX - w / 2, startY + 104, w, h, Text.literal("Hedef Oyuncu"));
        targetPlayerField.setMaxLength(16);
        targetPlayerField.setPlaceholder(Text.literal("Hedef oyuncu adı..."));
        targetPlayerField.setText(config.targetPlayer);
        this.addDrawableChild(targetPlayerField);

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Kaydet ve Kapat"),
            btn -> {
                config.targetPlayer = targetPlayerField.getText().trim();
                config.save();
                if (this.client != null) {
                    this.client.setScreen(parent);
                }
            }
        ).dimensions(centerX - w / 2, startY + 134, w, h).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 98, 0xFFFFFF);
    }

    @Override
    public void close() {
        if (targetPlayerField != null) {
            config.targetPlayer = targetPlayerField.getText().trim();
            config.save();
        }
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
