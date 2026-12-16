package com.example.upgradedwolves.items;

import com.example.upgradedwolves.UpgradedWolves;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.LeadItem;


public class TugOfWarRopeItem extends LeadItem {
    public TugOfWarRopeItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }
    
    public boolean canLeashMob(Mob entity, Player player) {
		return entity instanceof Wolf;
	}
    
}
