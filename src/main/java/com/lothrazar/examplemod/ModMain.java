package com.lothrazar.examplemod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ModMain.MODID)
public class ModMain {

  public static final String MODID = "examplemod";
  public static final Logger LOGGER = LogManager.getLogger();
  public static AutoAttackHandler AUTO_ATTACK_HANDLER;

  public ModMain() {
    IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
    ModRegistry.BLOCKS.register(eventBus);
    ModRegistry.ITEMS.register(eventBus);
    ModRegistry.TILE_ENTITIES.register(eventBus);
    new ConfigManager();
    FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
    FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setupClient);
    FMLJavaModLoadingContext.get().getModEventBus().addListener(AutoAttackHandler::registerKeyMappings);
  }

  private void setup(final FMLCommonSetupEvent event) {
    // Common setup can stay empty for this client-only feature.
  }

  private void setupClient(final FMLClientSetupEvent event) {
    AUTO_ATTACK_HANDLER = new AutoAttackHandler();
    MinecraftForge.EVENT_BUS.register(AUTO_ATTACK_HANDLER);
  }
}
