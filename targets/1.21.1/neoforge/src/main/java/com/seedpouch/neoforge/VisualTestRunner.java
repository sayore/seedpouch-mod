package com.seedpouch.neoforge;

import com.seedpouch.client.SeedPouchScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.io.File;

public class VisualTestRunner {
    private enum Stage {
        INIT,
        CREATING_WORLD,
        WAIT_WORLD,
        RUN_DEMO,
        OPEN_UI,
        SHOT_UI,
        DONE
    }

    private Stage stage = Stage.INIT;
    private int waitTicks = 0;

    @SubscribeEvent
    public void onScreenInit(ScreenEvent.Init.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getScreen() instanceof AccessibilityOnboardingScreen) {
            mc.options.onboardAccessibility = false;
            mc.options.save();
            mc.setScreen(new TitleScreen());
        } else if (stage == Stage.INIT && event.getScreen() instanceof TitleScreen) {
            mc.options.pauseOnLostFocus = false;
            mc.options.tutorialStep = TutorialSteps.NONE;
            mc.getTutorial().stop();
            mc.options.save();
            stage = Stage.CREATING_WORLD;
            waitTicks = 10;
        }
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        switch (stage) {
            case CREATING_WORLD -> {
                stage = Stage.WAIT_WORLD;
                String worldName = "seedpouch_visual_test_" + System.currentTimeMillis();
                mc.createWorldOpenFlows().createFreshLevel(
                        worldName,
                        new net.minecraft.world.level.LevelSettings(
                                worldName,
                                net.minecraft.world.level.GameType.CREATIVE,
                                false,
                                net.minecraft.world.Difficulty.PEACEFUL,
                                true,
                                new net.minecraft.world.level.GameRules(),
                                net.minecraft.world.level.WorldDataConfiguration.DEFAULT
                        ),
                        new net.minecraft.world.level.levelgen.WorldOptions(12345L, false, false),
                        registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                                .getHolderOrThrow(WorldPresets.FLAT)
                                .value()
                                .createWorldDimensions(),
                        mc.screen
                );
            }
            case WAIT_WORLD -> {
                if (mc.player != null && mc.level != null && mc.screen == null) {
                    stage = Stage.RUN_DEMO;
                    waitTicks = 15;
                }
            }
            case RUN_DEMO -> {
                if (mc.player != null) {
                    mc.player.connection.sendCommand("seedpouch demo");
                    stage = Stage.OPEN_UI;
                    waitTicks = 15;
                }
            }
            case OPEN_UI -> {
                SeedPouchScreen.openForHand(InteractionHand.MAIN_HAND);
                stage = Stage.SHOT_UI;
                waitTicks = 15;
            }
            case SHOT_UI -> {
                File dir = new File(mc.gameDirectory, "screenshots");
                if (!dir.exists()) dir.mkdirs();
                Screenshot.grab(mc.gameDirectory, "seedpouch_01_ui.png", mc.getMainRenderTarget(), msg -> {});
                stage = Stage.DONE;
                mc.stop();
            }
            default -> {}
        }
    }
}
