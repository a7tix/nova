package dev.nova;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class MenuScreen extends Screen {
    private static final int W = 440, H = 260, SIDE = 108;
    private static final int LIST_X = SIDE + 10, LIST_Y = 44, LIST_H = H - 52, CARD_W = 157, CARD_H = 34;
    private static final int[] ACCENTS = {0xFF75ACE0, 0xFF9B5CFF, 0xFFFF6B70, 0xFF8EE070, 0xFFFF7AC0};

    private static int category = 0;
    private String query = "";
    private float scroll, target, scale, left, top;
    private long last = Util.getMeasuringTimeMs();

    public MenuScreen() {
        super(Text.literal("Nova Visuals"));
    }

    private List<Modules.Module> visible() {
        String q = query.toLowerCase();
        // при поиске ищем по всем категориям
        return Modules.ALL.stream().filter(m -> q.isEmpty()
                ? m.category == category
                : (m.name + " " + m.description).toLowerCase().contains(q)).toList();
    }

    private float maxScroll() {
        int rows = (visible().size() + 1) / 2;
        return Math.max(0, rows * (CARD_H + 6) - 6 - LIST_H);
    }

    private void layout() {
        scale = Math.min(1f, Math.min((width - 12f) / W, (height - 12f) / H));
        left = (width - W * scale) / 2;
        top = (height - H * scale) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        layout();
        long now = Util.getMeasuringTimeMs();
        float step = Math.min(1f, (now - last) / 70f);
        last = now;
        scroll += (target - scroll) * step;

        int mx = (int) ((mouseX - left) / scale), my = (int) ((mouseY - top) / scale);
        int accent = ACCENTS[Math.floorMod(Modules.accent, ACCENTS.length)];

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(left, top);
        ctx.getMatrices().scale(scale, scale);

        round(ctx, -1, -1, W + 2, H + 2, 13, 0x30FFFFFF);
        round(ctx, 0, 0, W, H, 12, 0xE6131A17);
        ctx.fill(SIDE, 1, SIDE + 1, H - 1, 0x20FFFFFF);

        text(ctx, "Nova", 14, 15, accent);
        text(ctx, "Visuals", 14 + textRenderer.getWidth("Nova "), 15, 0xFFB8BEC4);

        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            int y = 38 + i * 26;
            boolean selected = i == category && query.isEmpty();
            if (selected) round(ctx, 8, y, SIDE - 16, 22, 7, 0x30FFFFFF);
            else if (inside(mx, my, 8, y, SIDE - 16, 22)) round(ctx, 8, y, SIDE - 16, 22, 7, 0x14FFFFFF);
            round(ctx, 16, y + 8, 6, 6, 3, selected ? accent : 0xFF7D858C);
            text(ctx, Modules.CATEGORIES[i], 29, y + 7, selected ? 0xFFFFFFFF : 0xFFB8BEC4);
        }

        for (int i = 0; i < ACCENTS.length; i++) {
            int x = 14 + i * 17;
            if (i == Modules.accent) round(ctx, x - 2, H - 24, 14, 14, 7, 0xFFFFFFFF);
            round(ctx, x, H - 22, 10, 10, 5, ACCENTS[i]);
        }

        List<Modules.Module> list = visible();
        text(ctx, query.isEmpty() ? Modules.CATEGORIES[category] : "Поиск", LIST_X, 12, 0xFFFFFFFF);
        long on = list.stream().filter(m -> m.enabled).count();
        text(ctx, "Модулей: " + list.size() + ", включено: " + on, LIST_X, 25, 0xFF8C949B);

        round(ctx, W - 128, 12, 118, 20, 7, 0x22FFFFFF);
        String shown = query.isEmpty() ? "Начните писать..." : textRenderer.trimToWidth(query, 100) + "_";
        text(ctx, shown, W - 120, 18, query.isEmpty() ? 0xFF7D858C : 0xFFFFFFFF);

        ctx.enableScissor(LIST_X, LIST_Y, W - 6, LIST_Y + LIST_H);
        for (int i = 0; i < list.size(); i++) {
            Modules.Module m = list.get(i);
            int x = cardX(i), y = cardY(i);
            m.anim += ((m.enabled ? 1 : 0) - m.anim) * step;
            boolean hover = inside(mx, my, x, y, CARD_W, CARD_H) && inside(mx, my, LIST_X, LIST_Y, W, LIST_H);
            round(ctx, x, y, CARD_W, CARD_H, 9, hover ? 0x2EFFFFFF : m.enabled ? 0x22FFFFFF : 0x12FFFFFF);
            text(ctx, m.name, x + 8, y + 7, m.enabled ? 0xFFFFFFFF : 0xFFB8BEC4);
            // описание мельче, чтобы помещалось
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(x + 8, y + 21);
            ctx.getMatrices().scale(0.75f, 0.75f);
            text(ctx, textRenderer.trimToWidth(m.description, 155), 0, 0, 0xFF8C949B);
            ctx.getMatrices().popMatrix();

            int tx = x + CARD_W - 28;
            round(ctx, tx, y + 11, 22, 12, 6, m.enabled ? accent : 0xFF414844);
            round(ctx, tx + 2 + Math.round(10 * m.anim), y + 13, 8, 8, 4, 0xFFFFFFFF);
        }
        ctx.disableScissor();
        ctx.getMatrices().popMatrix();
    }

    private int cardX(int i) { return LIST_X + (i % 2) * (CARD_W + 6); }

    private int cardY(int i) { return LIST_Y + (i / 2) * (CARD_H + 6) - Math.round(scroll); }

    private void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(textRenderer, s, x, y, color, false);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        layout();
        double mx = (click.x() - left) / scale, my = (click.y() - top) / scale;

        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            if (inside(mx, my, 8, 38 + i * 26, SIDE - 16, 22)) {
                category = i;
                query = "";
                scroll = target = 0;
                return true;
            }
        }
        for (int i = 0; i < ACCENTS.length; i++) {
            if (inside(mx, my, 12 + i * 17, H - 24, 14, 14)) {
                Modules.accent = i;
                return true;
            }
        }
        if (!inside(mx, my, LIST_X, LIST_Y, W - LIST_X, LIST_H)) return false;
        List<Modules.Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            if (inside(mx, my, cardX(i), cardY(i), CARD_W, CARD_H)) {
                list.get(i).enabled = !list.get(i).enabled;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        target = (float) Math.max(0, Math.min(maxScroll(), target - vertical * 24));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_0 && query.isEmpty()) {
            close();
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            scroll = target = 0;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (input.isValidChar() && query.length() < 24) {
            query += input.asString();
            scroll = target = 0;
        }
        return true;
    }

    @Override
    public void removed() {
        Modules.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
