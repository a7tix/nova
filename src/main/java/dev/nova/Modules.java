package dev.nova;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Modules {
    public static class Module {
        public final String name, description;
        public final int category;
        public boolean enabled;
        float anim; // положение переключателя 0..1

        Module(int category, String name, String description) {
            this.category = category;
            this.name = name;
            this.description = description;
        }
    }

    public static final String[] CATEGORIES = {"Visuals", "Interface", "Utils"};
    public static final List<Module> ALL = new ArrayList<>();
    public static int accent = 0;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova_visuals.json");

    static {
        add(0, "Ambience", "Цвета мира, время и небо", "Animations", "Анимации интерфейса",
               "Aspect Ratio", "Соотношение сторон экрана", "BlockOverlay", "Выделение блока",
               "ChinaHat", "Конус над головой", "Crosshair", "Кастомный прицел",
               "ColorSaturation", "Насыщенность цветов", "ClientSounds", "Звуки модулей",
               "Particles", "Красивые частицы", "Trails", "След за игроком");
        add(1, "FPS", "Счётчик кадров", "Coordinates", "Ваши координаты",
               "Armor", "Прочность брони", "Effects", "Активные эффекты",
               "KeyStrokes", "Нажатия WASD и мыши", "TargetHUD", "Здоровье цели");
        add(2, "Zoom", "Приближение камеры", "ToggleSprint", "Автоматический бег",
               "FullBright", "Яркость в темноте", "Waypoints", "Метки на карте");
    }

    private static void add(int category, String... pairs) {
        for (int i = 0; i < pairs.length; i += 2) ALL.add(new Module(category, pairs[i], pairs[i + 1]));
    }

    public static boolean enabled(String name) {
        for (Module m : ALL) if (m.name.equals(name)) return m.enabled;
        return false;
    }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            JsonObject json = new Gson().fromJson(Files.readString(FILE), JsonObject.class);
            if (json.has("accent")) accent = json.get("accent").getAsInt();
            for (Module m : ALL) {
                if (json.has(m.name)) m.enabled = json.get(m.name).getAsBoolean();
                m.anim = m.enabled ? 1 : 0;
            }
        } catch (Exception e) {
            System.err.println("Nova: не удалось загрузить конфиг: " + e);
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("accent", accent);
        for (Module m : ALL) json.addProperty(m.name, m.enabled);
        try {
            Files.writeString(FILE, json.toString());
        } catch (Exception e) {
            System.err.println("Nova: не удалось сохранить конфиг: " + e);
        }
    }
}
