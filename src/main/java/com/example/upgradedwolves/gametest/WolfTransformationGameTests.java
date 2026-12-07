package com.example.upgradedwolves.gametest;

import com.example.upgradedwolves.capabilities.IWolfStats;
import com.example.upgradedwolves.capabilities.WolfStatsEnum;
import com.example.upgradedwolves.capabilities.WolfStatsHandler;
import com.example.upgradedwolves.capabilities.WolfType;
import com.example.upgradedwolves.entities.TennisBallEntity;
import com.example.upgradedwolves.init.ModEntities;
import com.example.upgradedwolves.itemHandler.WolfToysHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Game tests for the three wolf training types. Each test exercises the real
 * training flow: a training event charged onto a shared meat stack held by a
 * mock player, then the wolf-interaction event that applies the trained type.
 *
 * <ul>
 *   <li>Fighter  (1): killing a monster with the food in hand.</li>
 *   <li>Scavenger (2): breaking a DropExperienceBlock (coal ore) with the food in hand.</li>
 *   <li>Show      (3): interacting with a villager with the food in hand.</li>
 * </ul>
 */
@GameTestHolder("upgradedwolves")
public class WolfTransformationGameTests {

    // The dev gametest server never calls ServerLifecycleHooks.handleServerAboutToStart,
    // so Forge's SERVER config stays unloaded and the entity-tick safety net
    // (Level.guardEntityTick) throws just before rendering any real failure.
    // Load the SERVER config once per test run so the safety net can read it
    // (this is the same call a real dedicated server makes, minus modifiers/events).
    private static boolean serverConfigLoaded;

    private static void ensureServerConfigsLoaded(GameTestHelper helper) {
        if (serverConfigLoaded) return;
        try {
            MinecraftServer server = helper.getLevel().getServer();
            if (server == null) return;
            Path dir = server.getWorldPath(new LevelResource("serverconfig"));
            if (!Files.isDirectory(dir)) Files.createDirectories(dir);
            ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.SERVER, dir);
            serverConfigLoaded = true;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static ItemStack createFoodStack() {
        return new ItemStack(Items.COOKED_BEEF, 1);
    }

    private static Player makeMockPlayer(GameTestHelper helper, ItemStack food) {
        Player player = helper.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, food);
        return player;
    }

    private static EntityInteract interactWithWolf(Player player, Wolf wolf) {
        return new EntityInteract(player, InteractionHand.MAIN_HAND, wolf);
    }

    @GameTest(template = "upgradedwolves:gametest_template")
    public void fighterWolfTransformsOnMonsterKill(GameTestHelper helper) {
        ensureServerConfigsLoaded(helper);
        ItemStack food = createFoodStack();
        Player player = makeMockPlayer(helper, food);

        Monster zombie = (Monster) helper.spawn(EntityType.ZOMBIE, new BlockPos(2, 2, 3));
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(2, 2, 2));

        // Kill the zombie with the food in hand -> training attribute 1 (fighter).
        MinecraftForge.EVENT_BUS.post(
                new LivingDeathEvent(zombie, helper.getLevel().damageSources().playerAttack(player)));

        MinecraftForge.EVENT_BUS.post(interactWithWolf(player, wolf));

        helper.assertValueEqual(WolfStatsHandler.getHandler(wolf).getWolfType(), 1, "fighter wolf type");
        helper.succeed();
    }

    @GameTest(template = "upgradedwolves:gametest_template")
    public void scavengerWolfTransformsOnCoalOreBreak(GameTestHelper helper) {
        ensureServerConfigsLoaded(helper);
        ItemStack food = createFoodStack();
        Player player = makeMockPlayer(helper, food);

        helper.setBlock(2, 1, 1, Blocks.COAL_ORE);
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(2, 2, 2));

        BlockPos rel = new BlockPos(2, 1, 1);
        // Break the ore with the food in hand -> training attribute 2 (scavenger).
        MinecraftForge.EVENT_BUS.post(
                new BreakEvent(helper.getLevel(), helper.absolutePos(rel), helper.getBlockState(rel), player));

        MinecraftForge.EVENT_BUS.post(interactWithWolf(player, wolf));

        helper.assertValueEqual(WolfStatsHandler.getHandler(wolf).getWolfType(), 2, "scavenger wolf type");
        helper.succeed();
    }

    @GameTest(template = "upgradedwolves:gametest_template")
    public void showWolfTransformsOnVillagerInteraction(GameTestHelper helper) {
        ensureServerConfigsLoaded(helper);
        ItemStack food = createFoodStack();
        Player player = makeMockPlayer(helper, food);

        Villager villager = (Villager) helper.spawn(EntityType.VILLAGER, new BlockPos(2, 2, 3));
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(2, 2, 2));

        // Interact with the villager with the food in hand -> training attribute 3 (show).
        MinecraftForge.EVENT_BUS.post(new EntityInteract(player, InteractionHand.MAIN_HAND, villager));

        MinecraftForge.EVENT_BUS.post(interactWithWolf(player, wolf));

        helper.assertValueEqual(WolfStatsHandler.getHandler(wolf).getWolfType(), 3, "show wolf type");
        helper.succeed();
    }

    /**
     * A user with a tamed wolf throws a wolf-chaseable toy (tennis ball); the wolf should
     * chase after it and attempt to retrieve it. The wolf is kept alive with free will
     * (not spawnWithNoFreeWill) and trained as a scavenger with enough intelligence to
     * enable the pick-up-item behavior; the throw replicates TennisBall.releaseUsing
     * with a zero charge bonus so the toy is cast at low power.
     */
    @GameTest(template = "upgradedwolves:gametest_template")
    public void tamedWolfRetrievesThrownTennisBall(GameTestHelper helper) {
        ensureServerConfigsLoaded(helper);

        Player player = helper.makeMockServerPlayerInLevel();

        // Spawn the wolf with free will intact so the pick-up-item chase goal engages.
        Wolf wolf = helper.spawn(EntityType.WOLF, new BlockPos(2, 2, 2));
        wolf.setTame(true, false);
        wolf.setOwnerUUID(player.getUUID());

        // Scavenger type with enough intelligence to enable the pick-up-item power-up
        // (intelligence level 2); strength 0 -> 3 inventory slots.
        IWolfStats handler = WolfStatsHandler.getHandler(wolf);
        handler.setWolfType(WolfType.Scavenger.getValue());
        handler.setLevel(WolfStatsEnum.Intelligence, 2);
        handler.handleWolfGoals();

        // Move the mock player to the WEST of the wolf, facing WEST, so the ball is
        // thrown AWAY from the wolf and the wolf must run after it. The wolf stays at
        // its spawn point (well inside the 5x5 arena) and the player is placed just
        // next to the wolf on the other side. Yaw convention: view = (-sin(yaw), 0, cos(yaw));
        // facing -x (away from the wolf to its east) means yaw = +90 degrees.
        Vec3 wolfPos = wolf.position();
        player.setPos(wolfPos.x - 1.0, wolfPos.y, wolfPos.z);
        player.setYRot(90.0F);
        player.setXRot(65.0F);

        // Throw the tennis ball away from the wolf, replicating the item's releaseUsing()
        // with a zero charge bonus. Low power and a steep downward pitch so the ball
        // lands just in front of the player, well inside the arena.
        TennisBallEntity toy = new TennisBallEntity(ModEntities.tennisBallEntityType, player, helper.getLevel());
        toy.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 0.2F, 1.0F);
        helper.getLevel().addFreshEntity(toy);

        // The wolf's position before the throw, so we can require it to have run after
        // the ball (guards against the test passing because the ball landed on, or bounced
        // back to, the wolf without the wolf ever moving).
        Vec3 wolfStart = wolf.position();

        helper.succeedWhen(() -> {
            IWolfStats h = WolfStatsHandler.getHandler(wolf);
            boolean retrieved = false;
            for (int i = 0; i < h.getInventory().getSlots(); i++) {
                if (h.getInventory().getStackInSlot(i).getItem() == WolfToysHandler.TENNIS_BALL) {
                    retrieved = true;
                    break;
                }
            }
            helper.assertTrue(wolf.position().distanceTo(wolfStart) >= 1.0,
                    "wolf should run after the thrown tennis ball");
            helper.assertTrue(retrieved, "wolf should retrieve the thrown tennis ball");
        });
    }
}
