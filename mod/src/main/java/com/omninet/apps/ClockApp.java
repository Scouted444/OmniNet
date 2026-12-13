package com.omninet.apps;

import com.ultreon.devices.api.app.Application;
import com.ultreon.devices.core.Laptop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** World Clock: the in-game time and day, the moon phase, the weather, and whether you can sleep yet. */
public class ClockApp extends Application {
    private static final int W = 190, H = 118;
    private static final String[] MOON = {"Full moon", "Waning gibbous", "Last quarter", "Waning crescent", "New moon",
            "Waxing crescent", "First quarter", "Waxing gibbous"};

    @Override
    public void init(NbtCompound intent) {
        setDefaultWidth(W);
        setDefaultHeight(H);
    }

    @Override
    public void render(DrawContext ctx, Laptop laptop, MinecraftClient mc, int x, int y, int mouseX, int mouseY, boolean active, float partialTicks) {
        ClientWorld world = mc.world;
        boolean day = world != null && world.isDay();
        ctx.fillGradient(x, y, x + W, y + H, day ? 0xFF3C8DE0 : 0xFF0B1230, day ? 0xFF9ED0FF : 0xFF25305C);
        super.render(ctx, laptop, mc, x, y, mouseX, mouseY, active, partialTicks);
        if (world == null) {
            return;
        }
        long t = world.getTimeOfDay();
        int ticks = (int) ((t + 6000) % 24000);
        int hours = ticks / 1000, minutes = (ticks % 1000) * 60 / 1000;
        String time = String.format("%02d:%02d", hours, minutes);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x + W / 2f, y + 10, 0);
        ctx.getMatrices().scale(3f, 3f, 1f);
        ctx.drawText(mc.textRenderer, time, -mc.textRenderer.getWidth(time) / 2, 0, 0xFFFFFFFF, true);
        ctx.getMatrices().pop();
        int line = y + 44;
        center(ctx, mc, "Day " + (t / 24000 + 1), x, line, 0xFFFFFFFF);
        center(ctx, mc, MOON[world.getMoonPhase()], x, line + 12, 0xFFE8E0B0);
        String weather = world.isThundering() ? "Thunderstorm" : world.isRaining() ? "Raining" : "Clear skies";
        center(ctx, mc, weather, x, line + 24, 0xFFD0E8FF);
        long dayTime = t % 24000;
        boolean sleep = world.isThundering() || (dayTime >= 12542 && dayTime <= 23460);
        center(ctx, mc, sleep ? "You can sleep now" : "Too early to sleep", x, line + 36, sleep ? 0xFF7CFC9A : 0xFFB0B8C8);
        String real = "Real time " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        center(ctx, mc, real, x, line + 54, 0xFF8090A8);
    }

    private static void center(DrawContext ctx, MinecraftClient mc, String s, int x, int y, int color) {
        ctx.drawText(mc.textRenderer, s, x + (W - mc.textRenderer.getWidth(s)) / 2, y, color, true);
    }

    @Override
    public void load(NbtCompound tag) {
    }

    @Override
    public void save(NbtCompound tag) {
    }
}
