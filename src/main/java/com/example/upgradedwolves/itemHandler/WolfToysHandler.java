package com.example.upgradedwolves.itemHandler;

import com.example.upgradedwolves.UpgradedWolves;
import com.example.upgradedwolves.items.FlyingDisk;
import com.example.upgradedwolves.items.MobPlushy;
import com.example.upgradedwolves.items.TennisBall;
import com.example.upgradedwolves.items.TugOfWarRopeItem;
import com.example.upgradedwolves.items.GoldenBone.EnchantedGoldenBone;
import com.example.upgradedwolves.items.GoldenBone.GoldenBone;
import com.example.upgradedwolves.utils.MobPlushyType;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;


public class WolfToysHandler {

    public static TennisBall TENNIS_BALL = new TennisBall(itemProps("tennis_ball"));
    public static FlyingDisk FLYING_DISK = new FlyingDisk(itemProps("flying_disk"));
    public static GoldenBone GOLDEN_BONE = new GoldenBone(itemProps("golden_bone"));
    public static EnchantedGoldenBone ENCHANTED_GOLDEN_BONE = new EnchantedGoldenBone(itemProps("enchanted_golden_bone"));
    public static TugOfWarRopeItem TUF_OF_WAR_ROPE = new TugOfWarRopeItem(itemProps("tug_of_war_rope"));
    public static MobPlushy ZOMBIE_PLUSHY = new MobPlushy(MobPlushyType.ZOMBIE, itemProps("zombie_plush"));
    public static MobPlushy SKELETON_PLUSHY = new MobPlushy(MobPlushyType.SKELETON, itemProps("skeleton_plush"));
    public static MobPlushy CREEPER_PLUSHY = new MobPlushy(MobPlushyType.CREEPER, itemProps("creeper_plush"));

    // 26.4 requires every Item to carry its registry id on its Properties at
    // construction time (Item.<init> resolves the description id + data-component
    // initializer from it). The id must match the one used in registerItems below.
    private static Item.Properties itemProps(String path) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, UpgradedWolves.getId(path)));
    }

    @SubscribeEvent
    public static void registerItems(final RegisterEvent event){
        event.register(ForgeRegistries.Keys.ITEMS,helper ->{
            helper.register(UpgradedWolves.getId("tennis_ball"),TENNIS_BALL);
            helper.register(UpgradedWolves.getId("golden_bone"),GOLDEN_BONE);
            helper.register(UpgradedWolves.getId("enchanted_golden_bone"),ENCHANTED_GOLDEN_BONE);
            helper.register(UpgradedWolves.getId("flying_disk"),FLYING_DISK);
            helper.register(UpgradedWolves.getId("tug_of_war_rope"),TUF_OF_WAR_ROPE);

            helper.register(UpgradedWolves.getId("zombie_plush"),ZOMBIE_PLUSHY);
            helper.register(UpgradedWolves.getId("skeleton_plush"),SKELETON_PLUSHY);
            helper.register(UpgradedWolves.getId("creeper_plush"),CREEPER_PLUSHY);
            }
        );
        
    }

    // Registered on the MOD event bus
    // Assume we have RegistryObject<Item> and RegistryObject<Block> called ITEM and BLOCK
    @SubscribeEvent
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
    // Add to ingredients tab
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            //event.accept(ITEM);
            event.accept(TENNIS_BALL);
            event.accept(FLYING_DISK);
            event.accept(GOLDEN_BONE);
            event.accept(ENCHANTED_GOLDEN_BONE);
            event.accept(TUF_OF_WAR_ROPE);
            event.accept(ZOMBIE_PLUSHY);
            event.accept(SKELETON_PLUSHY);
            event.accept(CREEPER_PLUSHY);
        }
    }

}
