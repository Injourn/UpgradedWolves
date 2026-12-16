package com.example.upgradedwolves.common;

import com.example.upgradedwolves.capabilities.IWolfStats;
import com.example.upgradedwolves.capabilities.WolfStatsEnum;
import com.example.upgradedwolves.capabilities.WolfStatsHandler;
import com.example.upgradedwolves.capabilities.WolfType;
import com.example.upgradedwolves.config.Config;
import com.example.upgradedwolves.itemHandler.WolfItemStackHandler;

import org.apache.logging.log4j.LogManager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class DamageHandler {
    //When the entity is attacked by a wolf
    public static void onEntityHurt(LivingHurtEvent event) {
        if(event.getSource().getDirectEntity() instanceof Wolf wolf){
            IWolfStats handler = WolfStatsHandler.getHandler(wolf);
            if(handler == null)
                return;
            event.setAmount(handler.getWolfStrength());
            int wolfAttackXp = Config.COMMON.wolfLevelling.wolfAttackXp.get();
            int fighterWolfAttackXp = Config.COMMON.wolfLevelling.fighterWolfAttackBonusXp.get();
            handler.addXp(WolfStatsEnum.Strength,wolfAttackXp + (handler.getWolfType() == WolfType.Fighter.getValue() 
            ? fighterWolfAttackXp : 0));
            if(event.getEntity() instanceof Monster)
                handler.addXp(WolfStatsEnum.Strength, Config.COMMON.wolfLevelling.wolfAttackXp.get());           
        }
    }
    public static void onWolfKill(LivingDeathEvent event){
        if(event.getSource().getDirectEntity() instanceof Wolf wolf){
            IWolfStats handler = WolfStatsHandler.getHandler(wolf);
            if(handler == null)
                return;
            handler.addXp(WolfStatsEnum.Intelligence, Config.COMMON.wolfLevelling.wolfKillIntXp.get());
            handler.addXp(WolfStatsEnum.Speed,Config.COMMON.wolfLevelling.wolfKillSpeedXp.get());
            wolf.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(handler.getWolfSpeed());
            LogManager.getLogger().info("Wolf intelligence Increased:" + handler.getXp(WolfStatsEnum.Intelligence) + " xp, lvl: " + handler.getLevel(WolfStatsEnum.Intelligence));
            if(!wolf.getMainHandItem().isEmpty()){
                if(wolf.level() instanceof ServerLevel serverLevel){
                    if(wolf.getOwner() != null){
                        wolf.getOwner().spawnAtLocation(serverLevel, wolf.getMainHandItem());
                    } else {
                        wolf.spawnAtLocation(serverLevel, wolf.getMainHandItem());
                    }
                }
                wolf.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);                
            }
        }
        //If the wolf dies
        else if(event.getEntity() instanceof Wolf wolf){
            IWolfStats handler = WolfStatsHandler.getHandler(wolf);
            if(handler == null)
                return;
            WolfItemStackHandler wolfInventory = handler.getInventory();
            if(wolf.level() instanceof ServerLevel serverLevel){
                for(int i = 0; i < wolfInventory.getSlots(); i++){
                    wolf.spawnAtLocation(serverLevel, wolfInventory.getStackInSlot(i));
                }
            }
        }
    }
}