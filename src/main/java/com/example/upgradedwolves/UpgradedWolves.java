package com.example.upgradedwolves;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

import com.example.upgradedwolves.capabilities.WolfStatsHandler;
import com.example.upgradedwolves.client.ClientHandler;
import com.example.upgradedwolves.common.DamageHandler;
import com.example.upgradedwolves.common.TrainingEventHandler;
import com.example.upgradedwolves.common.WolfPlayerInteraction;
import com.example.upgradedwolves.config.Config;
import com.example.upgradedwolves.gametest.ModGameTests;
import com.example.upgradedwolves.init.ModChestLoot;
import com.example.upgradedwolves.init.ModCommands;
import com.example.upgradedwolves.init.ModContainers;
import com.example.upgradedwolves.init.ModEntities;
import com.example.upgradedwolves.itemHandler.WolfToysHandler;
import com.example.upgradedwolves.network.PacketHandler;
import com.example.upgradedwolves.personality.WolfPersonality;
import com.example.upgradedwolves.powerup.PowerUpList;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(UpgradedWolves.ModId)
public class UpgradedWolves
{

    public static final String ModId = "upgradedwolves";
    // Directly reference a log4j logger.    
    public static final Logger LOGGER = LogManager.getLogger();

    public UpgradedWolves(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        // Register the setup method for modloading
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::setup);

        // Per-mod registry events
        RegisterEvent.getBus(modBusGroup).addListener(ModContainers::registerContainers);
        RegisterEvent.getBus(modBusGroup).addListener(ModEntities::onEntityTypeRegistration);
        RegisterEvent.getBus(modBusGroup).addListener(WolfToysHandler::registerItems);

        // Creative tab contents
        BuildCreativeModeTabContentsEvent.BUS.addListener(WolfToysHandler::buildContents);

        // Datagen
        GatherDataEvent.getBus(modBusGroup).addListener(ModChestLoot::gatherData);

        // Game tests (registers test functions + generates test instance data)
        ModGameTests.register(modBusGroup);

        // Commands
        RegisterCommandsEvent.BUS.addListener(ModCommands::onEntityTypeRegistration);

        // Game events
        LivingHurtEvent.BUS.addListener(Priority.HIGHEST, DamageHandler::onEntityHurt);
        LivingDeathEvent.BUS.addListener(DamageHandler::onWolfKill);
        LivingDeathEvent.BUS.addListener(WolfPlayerInteraction::OnLivingDeath);
        EntityInteractSpecific.BUS.addListener(Priority.HIGHEST, WolfPlayerInteraction::entityInteract);
        MobSpawnEvent.FinalizeSpawn.BUS.addListener(Priority.HIGHEST, WolfPlayerInteraction::onEntitySpawn);
        PlayerEvent.StartTracking.BUS.addListener(Priority.HIGHEST, WolfPlayerInteraction::onStartTracking);
        LivingJumpEvent.BUS.addListener(WolfPlayerInteraction::onWolfJump);
        LivingDestroyBlockEvent.BUS.addListener(WolfPlayerInteraction::onWolfDestroyBlock);
        LivingTickEvent.BUS.addListener(WolfPlayerInteraction::onWolfPickUp);
        EntityJoinLevelEvent.BUS.addListener(WolfPlayerInteraction::AddWolfGoals);
        LootingLevelEvent.BUS.addListener(WolfPlayerInteraction::SetLoot);
        BlockEvent.BreakEvent.BUS.addListener(TrainingEventHandler::BlockBreak);
        LivingDeathEvent.BUS.addListener(TrainingEventHandler::MobKill);
        EntityInteractSpecific.BUS.addListener(Priority.HIGHEST, TrainingEventHandler::VillagerInteract);

        // Register ourselves for server and other game events we are interested in
        ServerStartingEvent.BUS.addListener(this::onServerStarting);

        // Client-side registrations (entity renderers, menu screens)
        if (FMLLoader.getDist() == Dist.CLIENT) {
            ClientHandler.register(modBusGroup);
        }

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        context.registerConfig(ModConfig.Type.COMMON, Config.commonSpec);

        PowerUpList.RegisterPowerUps();
    }

    private void setup(final FMLCommonSetupEvent event)
    {
        // some preinit code
        LOGGER.info("HELLO FROM PREINIT");
        LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        PacketHandler.register();

        WolfStatsHandler.register();
        WolfPersonality.addGoals();
    }

    public void onServerStarting(ServerStartingEvent event) {
        // do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    public static boolean isDevBuild(){
        String version = getVersion();
        return "NONE".equals(version);
    }
    public static Identifier getId(String path){
        return Identifier.fromNamespaceAndPath(ModId, path);
    }
    public static String getVersion(){
        Optional<? extends ModContainer> o = ModList.getModContainerById(ModId);
        if(o.isPresent()){
            return o.get().getModInfo().getVersion().toString();
        }
        return "NONE";
    }
}
