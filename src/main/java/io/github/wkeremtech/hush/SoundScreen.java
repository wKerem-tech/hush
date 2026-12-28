package io.github.wkeremtech.hush;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SoundScreen extends ListScreen {
    private static final int LIMIT = 150;
    /** Fixed while the screen is open, so rows do not jump away under the mouse. */
    private final List<String> recent;
    private final long opened = System.currentTimeMillis();

    public SoundScreen(Screen parent) {
        super(Component.translatable("hush.title"), parent, true);
        recent = new ArrayList<>(Hush.heard().keySet()).reversed();
    }

    @Override
    protected Component emptyText() {
        return Component.translatable("hush.empty");
    }

    @Override
    protected String cross() {
        return "♪";
    }

    @Override
    protected List<Row> rows(String query) {
        Set<String> ids = new LinkedHashSet<>();
        if (query.isEmpty()) {
            long now = opened;
            // Fresh sounds first: that is why the player pressed the key.
            for (String id : recent) if (now - Hush.heard().getOrDefault(id, 0L) < 10_000) ids.add(id);
            ids.addAll(Hush.levels().all().keySet());
            ids.addAll(recent);
        } else {
            for (Identifier id : minecraft.getSoundManager().getAvailableSounds()) {
                String text = (Hush.name(id.toString()).getString() + " " + id).toLowerCase(Locale.ROOT);
                boolean all = true;
                for (String word : query.split("\\s+")) all &= text.contains(word);
                if (all) ids.add(id.toString());
            }
        }
        return ids.stream().sorted(query.isEmpty() ? (a, b) -> 0 : String::compareTo).limit(LIMIT).map(this::row).toList();
    }

    private Row row(String id) {
        int level = Hush.levels().get(id);
        Component state = level == 100 ? Component.translatable("hush.normal").withColor(0x9AA5B1)
                : level == 0 ? Component.translatable("hush.off").withColor(0xFF6A5A) : Component.literal(level + "%").withColor(0xFFD866);
        var detail = Component.empty().append(state).append("  ·  " + id.replaceFirst("^minecraft:", ""));
        Long when = Hush.heard().get(id);
        if (when != null) {
            long seconds = Math.max(0, (opened - when) / 1000);
            detail.append("  ·  ").append(seconds < 3 ? Component.translatable("hush.now") : Component.translatable("hush.ago", seconds));
        }
        return new Row(new ItemStack(level == 100 ? Items.NOTE_BLOCK : level == 0 ? Items.BARRIER : Items.WHITE_WOOL),
                Hush.name(id), detail, () -> {
                    Hush.levels().next(id);
                    Hush.save();
                    play(id);
                }, () -> play(id));
    }

    private void play(String id) {
        SimpleSoundInstance sound = SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(Identifier.parse(id)), 1.0F, 1.0F);
        Hush.trying(sound);
        minecraft.getSoundManager().play(sound);
    }

    @Override
    protected List<Button> footer() {
        return List.of(Button.builder(Component.translatable("hush.reset"), b -> {
            Hush.levels().clear();
            Hush.save();
            refresh();
        }).build());
    }
}
