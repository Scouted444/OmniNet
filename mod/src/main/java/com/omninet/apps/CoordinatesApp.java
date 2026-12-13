package com.omninet.apps;

import com.ultreon.devices.api.app.Application;
import com.ultreon.devices.api.app.component.Button;
import com.ultreon.devices.api.app.component.ItemList;
import com.ultreon.devices.core.Laptop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/** Coordinates: where you are, which way you face and what biome you're in, plus saved waypoints with distance and direction. */
public class CoordinatesApp extends Application {
    private static final int W = 240, H = 168;
    private ItemList<Waypoint> list;
    private final java.util.List<Waypoint> saved = new java.util.ArrayList<>();

    record Waypoint(String name, String dim, int x, int y, int z) {
        @Override
        public String toString() {
            return name + "  " + x + ", " + y + ", " + z;
        }
    }

    @Override
    public void init(NbtCompound intent) {
        setDefaultWidth(W);
        setDefaultHeight(H);
        list = new ItemList<>(4, 76, W - 8, 5);
        addComponent(list);
        Button add = new Button(4, H - 20, 78, 16, "Save here");
        add.setClickListener((mx, my, b) -> {
            ClientPlayerEntity p = MinecraftClient.getInstance().player;
            if (p != null) {
                saved.add(new Waypoint("Waypoint " + (saved.size() + 1), p.getWorld().getRegistryKey().getValue().toString(),
                        p.getBlockX(), p.getBlockY(), p.getBlockZ()));
                list.setItems(new java.util.ArrayList<>(saved));
                markDirty();
            }
        });
        addComponent(add);
        Button del = new Button(86, H - 20, 60, 16, "Delete");
        del.setClickListener((mx, my, b) -> {
            int i = list.getSelectedIndex();
            if (i >= 0 && i < saved.size()) {
                saved.remove(i);
                list.setItems(new java.util.ArrayList<>(saved));
                markDirty();
            }
        });
        addComponent(del);
        list.setItems(new java.util.ArrayList<>(saved));
    }

    @Override
    public void render(DrawContext ctx, Laptop laptop, MinecraftClient mc, int x, int y, int mouseX, int mouseY, boolean active, float partialTicks) {
        ctx.fill(x, y, x + W, y + H, 0xFF1B2230);
        super.render(ctx, laptop, mc, x, y, mouseX, mouseY, active, partialTicks);
        ClientPlayerEntity p = mc.player;
        if (p == null) {
            return;
        }
        BlockPos pos = p.getBlockPos();
        ctx.drawText(mc.textRenderer, "X " + pos.getX() + "   Y " + pos.getY() + "   Z " + pos.getZ(), x + 6, y + 6, 0xFFFFFFFF, true);
        float yaw = MathHelper.wrapDegrees(p.getYaw());
        String[] dirs = {"South", "South-West", "West", "North-West", "North", "North-East", "East", "South-East"};
        String facing = dirs[Math.floorMod(Math.round(yaw / 45f), 8)];
        ctx.drawText(mc.textRenderer, "Facing " + facing + " (" + Math.round((yaw + 360) % 360) + "°)", x + 6, y + 18, 0xFFB8C8E0, false);
        String biome = p.getWorld().getBiome(pos).getKey().map(k -> k.getValue().getPath().replace('_', ' ')).orElse("?");
        ctx.drawText(mc.textRenderer, "Biome: " + biome + "   Chunk " + (pos.getX() >> 4) + ", " + (pos.getZ() >> 4), x + 6, y + 30, 0xFFB8C8E0, false);
        Waypoint w = list.getSelectedItem();
        if (w != null) {
            double dx = w.x() + 0.5 - p.getX(), dz = w.z() + 0.5 - p.getZ();
            int dist = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
            float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float rel = MathHelper.wrapDegrees(bearing - p.getYaw());
            String arrow = Math.abs(rel) < 22.5f ? "^ ahead" : Math.abs(rel) > 157.5f ? "v behind" : rel > 0 ? "> to your right" : "< to your left";
            boolean here = w.dim().equals(p.getWorld().getRegistryKey().getValue().toString());
            ctx.drawText(mc.textRenderer, here ? w.name() + ": " + dist + " blocks, " + arrow : w.name() + " is in another dimension",
                    x + 6, y + 48, 0xFF7CFC9A, false);
        } else {
            ctx.drawText(mc.textRenderer, saved.isEmpty() ? "Save a waypoint to find your way back" : "Pick a waypoint for directions",
                    x + 6, y + 48, 0xFF8090A8, false);
        }
        ctx.drawText(mc.textRenderer, "Waypoints", x + 6, y + 64, 0xFFFFFFFF, false);
    }

    @Override
    public void load(NbtCompound tag) {
        saved.clear();
        NbtList l = tag.getList("waypoints", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < l.size(); i++) {
            NbtCompound c = l.getCompound(i);
            saved.add(new Waypoint(c.getString("name"), c.getString("dim"), c.getInt("x"), c.getInt("y"), c.getInt("z")));
        }
        if (list != null) {
            list.setItems(new java.util.ArrayList<>(saved));
        }
    }

    @Override
    public void save(NbtCompound tag) {
        NbtList l = new NbtList();
        for (Waypoint w : saved) {
            NbtCompound c = new NbtCompound();
            c.putString("name", w.name());
            c.putString("dim", w.dim());
            c.putInt("x", w.x());
            c.putInt("y", w.y());
            c.putInt("z", w.z());
            l.add(c);
        }
        tag.put("waypoints", l);
    }
}
