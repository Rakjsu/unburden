package io.github.rakjsu.unburden;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.fml.ModList;

/** Every part, what it does and whether it is on. Opened from the mod list. */
final class PartsScreen extends Screen {
    private static final int GRAY = 0xFFA0A0A0, WHITE = 0xFFFFFFFF, GOLD = 0xFFFFC04D, BUTTON = 50;
    private final Screen back;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 46);
    private final EnumSet<Part> off = EnumSet.noneOf(Part.class), before;
    private Rows rows;
    private boolean failed;

    PartsScreen(Screen back) {
        super(Component.translatable("unburden.settings"));
        this.back = back;
        for (Part p : Part.values()) if (!Part.savedOn(p)) off.add(p);
        before = EnumSet.copyOf(off);
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        rows = layout.addToContents(new Rows(minecraft));
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build(), s -> s.alignVerticallyBottom().paddingBottom(6));
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        rows.updateSize(width, layout);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        boolean restart = false;
        for (Part p : Part.values()) restart |= p.wanted() == off.contains(p);
        Component note = failed ? Component.translatable("unburden.settings.failed") : restart ? Component.translatable("unburden.settings.restart") : null;
        if (note != null) g.drawCenteredString(font, note, width / 2, height - 40, GOLD);
    }

    @Override
    public void onClose() {
        if (!off.equals(before) && !failed && !Part.save(off)) {
            failed = true;      // stays open once, so the message is read; the next click leaves
            return;
        }
        minecraft.setScreen(back);
    }

    private final class Rows extends ContainerObjectSelectionList<Row> {
        Rows(Minecraft mc) {
            super(mc, PartsScreen.this.width, layout.getContentHeight(), layout.getHeaderHeight(), 40);
            for (Part p : Part.values()) addEntry(new Row(p));
        }

        @Override public int getRowWidth() { return Math.min(380, PartsScreen.this.width - 40); }
    }

    private final class Row extends ContainerObjectSelectionList.Entry<Row> {
        private final Part part;
        private final CycleButton<Boolean> button;
        private final Component name, about;

        Row(Part part) {
            this.part = part;
            name = Component.translatable("unburden.part." + part.key);
            String rival = part.rival();
            about = rival == null ? Component.translatable("unburden.part." + part.key + ".about")
                : Component.translatable("unburden.settings.rival", ModList.get().getModContainerById(rival).map(m -> m.getModInfo().getDisplayName()).orElse(rival)).withStyle(ChatFormatting.ITALIC);
            button = CycleButton.onOffBuilder(rival == null && !off.contains(part)).displayOnlyValue().create(0, 0, BUTTON, 20, name, (b, on) -> {
                if (on) off.remove(part);
                else off.add(part);
                failed = false;
            });
            button.active = rival == null;
            button.setTooltip(Tooltip.create(Component.translatable("unburden.part." + part.key + ".about")));
        }

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean over, float partial) {
            g.drawString(font, name, left, top + 2, part.rival() == null ? WHITE : GRAY);
            List<FormattedCharSequence> lines = font.split(about, width - BUTTON - 12);
            for (int i = 0; i < Math.min(2, lines.size()); i++) g.drawString(font, lines.get(i), left, top + 14 + i * 10, GRAY);
            button.setPosition(left + width - BUTTON - 4, top + 7);
            button.render(g, mouseX, mouseY, partial);
        }

        @Override public List<? extends GuiEventListener> children() { return List.of(button); }
        @Override public List<? extends NarratableEntry> narratables() { return List.of(button); }
    }
}
