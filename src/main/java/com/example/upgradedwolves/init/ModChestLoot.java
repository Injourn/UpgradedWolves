package com.example.upgradedwolves.init;

import java.util.Set;

import com.example.upgradedwolves.loot_table.init.ModChestLootTable;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.common.data.RegistryDataBuilder;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

public class ModChestLoot{

    @SubscribeEvent
    public static void gatherData(final GatherDataEvent event){
        DataGenerator dataGenerator = event.getGenerator();
        PackOutput packOutput = dataGenerator.getPackOutput();

        var dataLayers = RegistryDataBuilder.of()
            .name("upgradedwolves")
            .reloadable(set -> set.add(Registries.LOOT_TABLE,
                new LootTableProvider(
                    Set.of(),
                    java.util.List.of(new LootTableProvider.SubProviderEntry(ModChestLootTable::new, LootContextParamSets.CHEST)))));

        dataGenerator.addProvider(event.includeServer(), dataLayers.reloadableGenerator(packOutput));
    }
}