package io.github.wkeremtech.hush;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.glfw.GLFW;

public final class Hush implements ClientModInitializer {
    public static final String ID = "hush";
    private static final int REMEMBER = 40;
    private static final Type TYPE = new TypeToken<Map<String, Integer>>() { }.getType();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(ID).resolve("sounds.json");

    public static KeyMapping open;
    private static Levels levels = new Levels();
    /** Sound id and when it was last heard, oldest first. */
    private static final Map<String, Long> heard = new LinkedHashMap<>();
    /** The one sound that is being tried out, which plays at the chosen volume but is not "heard". */
    private static SoundInstance preview;

    @Override
    public void onInitializeClient() {
        Map<String, Integer> saved = Store.load(FILE, TYPE, LinkedHashMap::new);
        levels = Levels.of(saved);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.hush.open", GLFW.GLFW_KEY_H, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new SoundScreen(mc.screen));
        });
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> mc.getSoundManager().addListener((sound, events, range) -> {
            if (sound != preview && sound.getSource() != SoundSource.UI && sound.getSource() != SoundSource.MUSIC) {
                hear(sound.getIdentifier().toString());
            }
        }));
    }

    public static Levels levels() {
        return levels;
    }

    public static Map<String, Long> heard() {
        return heard;
    }

    public static void save() {
        Store.save(FILE, levels.all());
    }

    static void trying(SoundInstance sound) {
        preview = sound;
    }

    private static void hear(String id) {
        heard.remove(id);
        heard.put(id, System.currentTimeMillis());
        if (heard.size() > REMEMBER) heard.remove(heard.keySet().iterator().next());
    }

    public static float factor(SoundInstance sound) {
        return levels.factor(sound.getIdentifier().toString());
    }

    /** The subtitle where there is one ("Creeper hisses"), else the id made readable. */
    static Component name(String id) {
        WeighedSoundEvents events = Minecraft.getInstance().getSoundManager().getSoundEvent(Identifier.parse(id));
        if (events != null && events.getSubtitle() != null) return events.getSubtitle();
        return Component.literal(id.substring(id.indexOf(':') + 1).replace('.', ' ').replace('_', ' '));
    }
}
