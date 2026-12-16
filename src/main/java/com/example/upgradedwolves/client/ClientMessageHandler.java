package com.example.upgradedwolves.client;

import java.util.Random;

import com.example.upgradedwolves.capabilities.IWolfStats;
import com.example.upgradedwolves.capabilities.TrainingHandler;
import com.example.upgradedwolves.capabilities.TrainingHandler.ITraining;
import com.example.upgradedwolves.capabilities.WolfStatsEnum;
import com.example.upgradedwolves.capabilities.WolfStatsHandler;
import com.example.upgradedwolves.common.TrainingEventHandler;
import com.example.upgradedwolves.network.message.CreateParticleForMobMessage;
import com.example.upgradedwolves.network.message.MovePlayerMessage;
import com.example.upgradedwolves.network.message.RenderMessage;
import com.example.upgradedwolves.network.message.SpawnLevelUpParticle;
import com.example.upgradedwolves.network.message.SyncWolfHandMessage;
import com.example.upgradedwolves.network.message.TrainingItemMessage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// Client-side implementations of this mod's server-to-client packets.
//
// The message classes in network.message are loaded on BOTH distributions
// because the dedicated server needs their encoders to send the packets. They
// must therefore not reference any client-only class: the JVM verifier eagerly
// loads classes needed to prove assignability at call sites (e.g. passing a
// LocalPlayer where a Player is expected), and Forge's RuntimeDistCleaner
// rejects client classes on a dedicated server. The message handle() methods
// delegate here through their enqueued lambdas behind a dist check, so this
// class is only ever loaded and verified on the client.
public final class ClientMessageHandler {
    private ClientMessageHandler() {
    }

    public static void handle(TrainingItemMessage message) {
        Minecraft mc = Minecraft.getInstance();
        if(mc.level == null)
            return;
        LocalPlayer player = (LocalPlayer)mc.level.getEntity(message.playerId);
        if(player == null)
            return;
        ItemStack foodItem = TrainingEventHandler.getFoodStack(player);
        ITraining handler = TrainingHandler.getHandler(foodItem);
        if(handler == null)
            return;
        handler.setAttribute(message.wolfValue);
    }

    public static void handle(RenderMessage message) {
        Minecraft mc = Minecraft.getInstance();
        Wolf wolf = (Wolf)mc.level.getEntity(message.wolfId);
        IWolfStats handler = WolfStatsHandler.getHandler(wolf);
        if(message.renderType){
            handler.setWolfType(message.wolfValue);
            handler.setWolffur(message.wolfFur);
        }
        else
            handler.clearRopeHolder();
    }

    public static void handle(MovePlayerMessage message) {
        Minecraft mc = Minecraft.getInstance();
        Player playerIn = (Player)mc.level.getPlayerByUUID(message.playerId);
        playerIn.setDeltaMovement(playerIn.getDeltaMovement().add(Math.copySign(message.d0 * message.d0 * 0.5D, -message.d0), Math.copySign(message.d1 * message.d1 * 0.5D, -message.d1), Math.copySign(message.d2 * message.d2 * 0.5D, -message.d2)));
    }

    public static void handle(SpawnLevelUpParticle message) {
        Minecraft mc = Minecraft.getInstance();
        Wolf wolf = (Wolf)mc.level.getEntity(message.wolfId);
        WolfStatsEnum stat = WolfStatsEnum.values()[message.statId];
        if(wolf.getOwner() == mc.player && message.statId != 3){
            mc.player.sendSystemMessage(Component.translatable("chat.upgradedwolves.level_up",wolf.getName(),stat.toString()));
        }
        Random r = new Random();
        ParticleOptions pt = ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFF);
        switch(stat){
            case Strength:
            pt = ParticleTypes.FLAME;
            break;
            case Intelligence:
            pt = SpellParticleOption.create(ParticleTypes.EFFECT, 0xFFFFFF, 1.0F);
            break;
            case Speed:
            pt = ParticleTypes.FIREWORK;
            break;
            case Love:
            pt = ParticleTypes.HEART;
            break;
        }
        for(int i = 0; i < 15; i++)
            mc.level.addParticle(pt, wolf.getPosition(1).x() + r.nextDouble(), wolf.getPosition(1).y() + r.nextDouble(), wolf.getPosition(1).z() + r.nextDouble(), r.nextDouble()/5, r.nextDouble()/5, r.nextDouble()/5);
    }

    public static void handle(SyncWolfHandMessage message) {
        Minecraft mc = Minecraft.getInstance();
        Wolf wolf = (Wolf)mc.level.getEntity(message.wolfId);
        wolf.setItemInHand(InteractionHand.MAIN_HAND, message.item);
    }

    public static void handle(CreateParticleForMobMessage message) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = (Entity)mc.level.getEntity(message.entityId);
        Random r = new Random();

        for(int i = 0; i < message.count; i++)
            mc.level.addParticle(message.particleData, entity.getPosition(1).x + r.nextDouble(), entity.getPosition(1).y + r.nextDouble(), entity.getPosition(1).z + r.nextDouble(), r.nextDouble()/5, r.nextDouble()/5, r.nextDouble()/5);
    }
}