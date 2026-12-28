package io.github.wkeremtech.hush.test;

import io.github.wkeremtech.hush.Hush;
import io.github.wkeremtech.hush.SoundScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            world.getServer().runCommand("playsound minecraft:entity.villager.ambient neutral @p");
            world.getServer().runCommand("playsound minecraft:block.anvil.land block @p");
            context.waitTicks(20);
            check(context.computeOnClient(mc -> Hush.heard().containsKey("minecraft:block.anvil.land")), "played sounds are noticed");
            context.getInput().pressKey(Hush.open);
            context.waitForScreen(SoundScreen.class);
            context.waitTicks(3);
            context.takeScreenshot("heard");
            context.getInput().typeChars("creeper primed");
            context.waitTicks(3);
            click(context);
            context.takeScreenshot("search");
            check(context.computeOnClient(mc -> Hush.levels().all().size()) == 1, "clicking turns a sound down");
            click(context);
            click(context);
            String id = context.computeOnClient(mc -> Hush.levels().all().keySet().iterator().next());
            check(context.computeOnClient(mc -> Hush.levels().get(id)) == 0, "three clicks turn it off");
            check(id.equals("minecraft:entity.creeper.primed"), "the searched sound was changed");
            context.setScreen(() -> null);
            check(context.computeOnClient(mc -> Hush.factor(SimpleSoundInstance.forUI(SoundEvents.CREEPER_PRIMED, 1))) == 0, "that sound is silent");
            check(context.computeOnClient(mc -> Hush.factor(SimpleSoundInstance.forUI(SoundEvents.CREEPER_HURT, 1))) == 1, "other sounds are not");
        }
    }

    private static void click(ClientGameTestContext context) {
        context.getInput().setCursorPos(context.computeOnClient(mc -> mc.getWindow().getScreenWidth() / 2.0), 125);
        context.getInput().pressMouse(0);
        context.waitTicks(3);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
