package com.example.upgradedwolves.client;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.example.upgradedwolves.containers.WolfContainer;
import com.example.upgradedwolves.containers.WolfScreen;
import com.example.upgradedwolves.entities.FlyingDiskEntity;
import com.example.upgradedwolves.entities.TennisBallEntity;
import com.example.upgradedwolves.entities.UpgradedWolfModel;
import com.example.upgradedwolves.entities.UpgradedWolfRenderer;
import com.example.upgradedwolves.entities.plushy.CreeperPlushyModel;
import com.example.upgradedwolves.entities.plushy.MobPlushyEntity;
import com.example.upgradedwolves.entities.plushy.MobPlushyRenderer;
import com.example.upgradedwolves.entities.plushy.SkeletonPlushyModel;
import com.example.upgradedwolves.entities.plushy.ZombiePlushyModel;
import com.example.upgradedwolves.init.ModContainers;
import com.example.upgradedwolves.init.ModEntities;
import com.example.upgradedwolves.init.ModModelLayers;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.RegisterEvent;

// Client-only registrations. FG7 no longer supports @OnlyIn on mod classes;
// this class is only touched from UpgradedWolves behind an FMLLoader.getDist() check.
public class ClientHandler {
    public static void register(BusGroup modBusGroup) {
        RegisterEvent.getBus(modBusGroup).addListener(ClientHandler::onClientRegistryRegister);

        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(event -> {
            event.registerLayerDefinition(ModModelLayers.UPGRADED_WOLF, UpgradedWolfModel::createBodyLayer);
            event.registerLayerDefinition(ModModelLayers.ZOMBIE_PLUSH, ZombiePlushyModel::createBodyLayer);
            event.registerLayerDefinition(ModModelLayers.CREEPER_PLUSH, CreeperPlushyModel::createBodyLayer);
            event.registerLayerDefinition(ModModelLayers.SKELETON_PLUSH, SkeletonPlushyModel::createBodyLayer);
        });

        // In 26.4 the entity renderer registry is bootstrapped (and frozen) by vanilla
        // before mods register, so vanilla entries like minecraft:wolf cannot be
        // overridden through RegisterEvent. AddLayers fires after every renderer map
        // rebuild (including resource reloads), so swapping the entry here keeps the
        // upgraded wolf renderer in place for the whole session.
        EntityRenderersEvent.AddLayers.BUS.addListener(ClientHandler::onAddLayers);
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        EntityRenderDispatcher dispatcher = event.getContext().getEntityRenderDispatcher();
        Map<EntityType<?>, EntityRenderer<?, ?>> renderers = new HashMap<>(dispatcher.renderers);
        renderers.put(EntityTypes.WOLF, new UpgradedWolfRenderer(event.getContext()));
        dispatcher.renderers = Collections.unmodifiableMap(renderers);
    }

    private static void onClientRegistryRegister(RegisterEvent event) {
        ResourceKey<? extends Registry<?>> registryKey = event.getRegistryKey();
        if (registryKey == ClientRegistries.ENTITY_RENDERER) {
            // The entity renderer registry stores EntityRendererProvider functional
            // interfaces, so each registration supplies a typed provider factory.
            event.register(ClientRegistries.ENTITY_RENDERER, entityRendererKey(ModEntities.tennisBallEntityType),
                    ClientHandler::tennisBallRendererProvider);
            event.register(ClientRegistries.ENTITY_RENDERER, entityRendererKey(ModEntities.flyingDiskEntityType),
                    ClientHandler::flyingDiskRendererProvider);
            event.register(ClientRegistries.ENTITY_RENDERER, entityRendererKey(ModEntities.mobPlushyEntityType),
                    ClientHandler::mobPlushyRendererProvider);
        } else if (registryKey == ClientRegistries.MENU_SCREEN) {
            event.register(ClientRegistries.MENU_SCREEN, menuScreenKey(ModContainers.WOLF_CONTAINER),
                    ClientHandler::wolfScreenConstructor);
        }
    }

    private static EntityRendererProvider<TennisBallEntity> tennisBallRendererProvider() {
        return context -> new ThrownItemRenderer<>(context);
    }

    private static EntityRendererProvider<FlyingDiskEntity> flyingDiskRendererProvider() {
        return context -> new ThrownItemRenderer<>(context);
    }

    private static EntityRendererProvider<MobPlushyEntity> mobPlushyRendererProvider() {
        return MobPlushyRenderer::new;
    }

    private static MenuScreens.ScreenConstructor<WolfContainer, WolfScreen> wolfScreenConstructor() {
        return WolfScreen::new;
    }

    private static Identifier entityRendererKey(EntityType<?> entityType) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
    }

    private static Identifier menuScreenKey(MenuType<?> menuType) {
        return BuiltInRegistries.MENU.getKey(menuType);
    }
}
