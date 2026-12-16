package com.example.upgradedwolves.entities.goals;

import com.example.upgradedwolves.capabilities.IWolfStats;
import com.example.upgradedwolves.capabilities.WolfStatsEnum;
import com.example.upgradedwolves.capabilities.WolfStatsHandler;
import com.example.upgradedwolves.config.Config;
import com.example.upgradedwolves.itemHandler.WolfToysHandler;
import com.example.upgradedwolves.network.message.MovePlayerMessage;
import com.example.upgradedwolves.network.message.RenderMessage;

import com.example.upgradedwolves.network.PacketHandler;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class TugOfWarGaol extends Goal {
    protected int timeActive;
    protected Wolf wolf;
    protected Player playerIn;

    public TugOfWarGaol(Wolf Wolf){
        this.wolf = Wolf;
        this.timeActive = 0;
    }

    @Override
    public boolean canUse() {
        IWolfStats handler = WolfStatsHandler.getHandler(wolf);
        if(handler.getRopeHolder() != null){
            playerIn = (Player)handler.getRopeHolder();
            timeActive = 0;
            return true;
        }
        return false;
    }

    public boolean canContinueToUse(){
        double distance = wolf.getPosition(1).distanceToSqr(playerIn.getPosition(1));
        if(timeActive++ < 20*15 && distance < 64){
            return true;
        } else {
            if (wolf.level() instanceof ServerLevel serverLevel) {
                wolf.spawnAtLocation(serverLevel, new ItemStack(WolfToysHandler.TUF_OF_WAR_ROPE));
            }
            playerIn = null;
            IWolfStats handler = WolfStatsHandler.getHandler(wolf);
            handler.clearRopeHolder();
            handler.addXp(WolfStatsEnum.Strength, Config.COMMON.wolfLevelling.tugOfWarStrengthBonus.get());
            PacketHandler.INSTANCE.send(new RenderMessage( wolf.getId(),0,0,false),PacketDistributor.TRACKING_ENTITY.with(wolf));
            return false;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (playerIn == null)
            return;
        double distance = wolf.distanceTo(playerIn);
        if (distance <= 1.0E-5D)
            return;
        // Face the rope holder
        float yaw = (float)(Math.atan2(playerIn.getZ() - wolf.getZ(), playerIn.getX() - wolf.getX()) * 180.0D / Math.PI) - 90.0F;
        wolf.setYRot(yaw);
        wolf.getLookControl().setLookAt(playerIn, 10.0F, wolf.getMaxHeadXRot());
        // Lean away from the rope holder, keeping the rope taut
        double d0 = (wolf.getX() - playerIn.getX()) / distance;
        double d1 = (wolf.getY() - playerIn.getY()) / distance;
        double d2 = (wolf.getZ() - playerIn.getZ()) / distance;
        // Gentle constant push away from the rope holder (≈0.02/tick; ground friction gives terminal ~0.2)
        double push = 0.02D;
        wolf.setDeltaMovement(wolf.getDeltaMovement().add(d0 * push, d1 * push, d2 * push));
        if (distance > 4.0D) {
            // Pull the player toward the wolf
            PacketHandler.INSTANCE.send(new MovePlayerMessage(playerIn.getUUID(),-d0,-d1,-d2),PacketDistributor.PLAYER.with((ServerPlayer)playerIn));
        }
        
    }

}
