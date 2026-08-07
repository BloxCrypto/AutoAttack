package com.lothrazar.examplemod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoAttackHandler {

  public static final KeyMapping TOGGLE_KEY = new KeyMapping(
      "key." + ModMain.MODID + ".toggle",
      KeyConflictContext.IN_GAME,
      InputConstants.getKey("key.keyboard.j"),
      "key.categories." + ModMain.MODID
  );

  private static boolean enabled = ConfigManager.AUTO_ATTACK_ENABLED.get();
  private static int cooldownTicks = 0;

  public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
    event.register(TOGGLE_KEY);
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.END) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();

    if (TOGGLE_KEY.consumeClick()) {
      enabled = !enabled;
      if (minecraft.player != null) {
        minecraft.player.displayClientMessage(Component.literal("Auto Attack " + (enabled ? "enabled" : "disabled")), true);
      }
      return;
    }

    if (!enabled || minecraft.player == null || minecraft.level == null || minecraft.gameMode == null) {
      return;
    }

    if (cooldownTicks > 0) {
      cooldownTicks--;
      return;
    }

    if (minecraft.hitResult == null || minecraft.hitResult.getType() != HitResult.Type.ENTITY) {
      return;
    }

    Entity target = ((EntityHitResult) minecraft.hitResult).getEntity();
    if (!target.isAlive()) {
      return;
    }

    if (!(target instanceof Player) && !(target instanceof Mob)) {
      return;
    }

    minecraft.gameMode.attack(minecraft.player, target);
    cooldownTicks = getAttackCooldownTicks(minecraft.player);
  }

  private int getAttackCooldownTicks(Player player) {
    float strengthDelay = player.getCurrentItemAttackStrengthDelay();
    if (strengthDelay <= 0.0F) {
      strengthDelay = 1.0F;
    }
    return Math.max(1, (int) Math.ceil(strengthDelay * 20.0F));
  }
}
