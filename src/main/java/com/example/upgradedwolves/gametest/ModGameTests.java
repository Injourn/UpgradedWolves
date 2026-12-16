package com.example.upgradedwolves.gametest;

import java.util.Map;

import com.example.upgradedwolves.UpgradedWolves;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.common.data.RegistryDataBuilder;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.gametest.ForgeGameTestHooks;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Registers this mod's game tests with the Forge 26.4 game test framework.
 *
 * <p>Test methods are gathered from {@link WolfTransformationGameTests} via
 * {@link ForgeGameTestHooks#gatherTests}. Each test's function is then registered
 * into the {@link Registries#TEST_FUNCTION} registry through the per-mod
 * {@link RegisterEvent}, and a datapack entry for each test instance is generated
 * into the {@link Registries#TEST_INSTANCE} world registry by datagen (run the
 * {@code data} run config to produce them).</p>
 */
public class ModGameTests {
    private static Map<Identifier, ForgeGameTestHooks.TestReference> tests;

    public static void register(BusGroup modBusGroup) {
        // The test methods are instance methods, so gatherTests needs a real receiver
        // instance; passing null makes every test fail with a bare NullPointerException.
        tests = ForgeGameTestHooks.gatherTests(WolfTransformationGameTests.class, new WolfTransformationGameTests());
        if (tests.isEmpty())
            return;

        RegisterEvent.getBus(modBusGroup).addListener(ModGameTests::registerTestFunctions);
        GatherDataEvent.getBus(modBusGroup).addListener(ModGameTests::generateGameTests);
    }

    private static void registerTestFunctions(RegisterEvent event) {
        if (event.getRegistryKey() != Registries.TEST_FUNCTION)
            return;

        for (var entry : tests.entrySet())
            event.register(Registries.TEST_FUNCTION, entry.getKey(), entry.getValue()::consumer);
    }

    private static void generateGameTests(GatherDataEvent event) {
        if (!event.includeServer() || tests.isEmpty())
            return;

        var gen = event.getGenerator();
        var packOutput = gen.getPackOutput();

        var registrySet = new RegistrySetBuilder()
            .add(Registries.TEST_INSTANCE, ctx -> {
                var envs = ctx.lookup(Registries.TEST_ENVIRONMENT);
                for (var entry : tests.entrySet()) {
                    var rdata = entry.getValue().data();
                    var env = envs.getOrThrow(ResourceKey.create(Registries.TEST_ENVIRONMENT, rdata.environment()));

                    var edata = new TestData<Holder<TestEnvironmentDefinition<?>>>(
                        env,
                        rdata.dimension(),
                        rdata.structure(),
                        rdata.maxTicks(),
                        rdata.setupTicks(),
                        rdata.required(),
                        rdata.rotation(),
                        rdata.manualOnly(),
                        rdata.maxAttempts(),
                        rdata.requiredSuccesses(),
                        rdata.skyAccess(),
                        rdata.padding()
                    );

                    var funcKey = ResourceKey.create(Registries.TEST_FUNCTION, entry.getKey());
                    var func = BuiltInRegistries.TEST_FUNCTION.get(funcKey).orElse(null);
                    if (func == null)
                        throw new IllegalStateException("Could not find referenced function `" + entry.getKey());

                    var testKey = ResourceKey.create(Registries.TEST_INSTANCE, entry.getKey());
                    ctx.register(testKey, new FunctionGameTestInstance(funcKey, edata));
                }
            });

        var builder = RegistryDataBuilder.of().name(UpgradedWolves.ModId);
        builder.world(registrySet);
        builder.name("Game Tests: " + UpgradedWolves.ModId);
        gen.addProvider(event.includeServer(), builder.worldGenerator(packOutput));
    }
}