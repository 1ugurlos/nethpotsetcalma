package com.nethpotsetcalma;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v2.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v2.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class NethpotSetCalmaClient implements ClientModInitializer {
    private static ModConfig config;
    private static boolean openGuiNextTick = false;

    @Override
    public void onInitializeClient() {
        config = ModConfig.load();

        ClientCommandRegistrationCallback.EVENT.register(this::registerCommands);
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
    }

    private void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandRegistryAccess registryAccess) {
        dispatcher.register(literal("hud").executes(ctx -> {
            openGuiNextTick = true;
            return 1;
        }));
    }

    private void onClientTick(MinecraftClient client) {
        if (openGuiNextTick) {
            openGuiNextTick = false;
            client.setScreen(new SettingsScreen(client.currentScreen, config));
        }

        if (client.player == null || client.world == null || client.getNetworkHandler() == null) {
            return;
        }

        if (config.otoAyril && !config.targetPlayer.isBlank()) {
            String target = config.targetPlayer.trim();
            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                if (player == client.player) continue;
                if (player.getGameProfile().getName().equalsIgnoreCase(target)) {
                    if (player.squaredDistanceTo(client.player) <= 9.0D) {
                        disconnect(client, "Oto Ayrıl: " + target + " 3 blok yaklaştı.");
                        return;
                    }
                }
            }
        }

        if (config.otoSpawn && (hasTargetNetherite(client) || hasDroppedTargetNetherite(client))) {
            disconnect(client, "Oto Spawn: Netherite set veya kılıç algılandı.");
        }
    }

    private boolean hasTargetNetherite(MinecraftClient client) {
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            if (isTargetNetherite(client.player.getInventory().getStack(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean hasDroppedTargetNetherite(MinecraftClient client) {
        Box box = client.player.getBoundingBox().expand(8.0D);
        List<ItemEntity> drops = client.world.getEntitiesByClass(ItemEntity.class, box, e -> true);
        for (ItemEntity drop : drops) {
            if (isTargetNetherite(drop.getStack())) {
                return true;
            }
        }
        return false;
    }

    private boolean isTargetNetherite(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == Items.NETHERITE_HELMET
            || item == Items.NETHERITE_CHESTPLATE
            || item == Items.NETHERITE_LEGGINGS
            || item == Items.NETHERITE_BOOTS
            || item == Items.NETHERITE_SWORD;
    }

    private void disconnect(MinecraftClient client, String reason) {
        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().onDisconnect(new DisconnectS2CPacket(Text.literal(reason)));
        }
    }

    private void renderHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || config == null) return;

        int x = 8;
        int y = 8;
        if (config.watermark) {
            context.drawTextWithShadow(client.textRenderer, "NethpotSetCalma", x, y, 0xFFFFFF);
            y += 12;
        }
        context.drawTextWithShadow(client.textRenderer, "Set Calma: " + (config.setCalma ? "ON" : "OFF"), x, y, config.setCalma ? 0x55FF55 : 0xFF5555);
        context.drawTextWithShadow(client.textRenderer, "Oto Ayril: " + (config.otoAyril ? "ON" : "OFF"), x, y + 10, config.otoAyril ? 0x55FF55 : 0xFF5555);
        context.drawTextWithShadow(client.textRenderer, "Oto Spawn: " + (config.otoSpawn ? "ON" : "OFF"), x, y + 20, config.otoSpawn ? 0x55FF55 : 0xFF5555);
    }
}
