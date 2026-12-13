package com.omninet.apps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.omninet.OmniNet;
import com.ultreon.devices.api.app.Application;
import com.ultreon.devices.api.app.component.Button;
import com.ultreon.devices.api.app.component.ItemList;
import com.ultreon.devices.core.Laptop;
import com.ultreon.devices.programs.gitweb.component.GitWebFrame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** OmniNet Explorer: every site in a list on the left, the page on the right. The list comes from OmniNet's sites.json. */
public class ExplorerApp extends Application {
    private static final int W = 362, H = 224, LIST_W = 112;
    private ItemList<Site> list;
    private GitWebFrame frame;
    private String status = "Loading sites...";

    record Site(String address, String title, String group) {
        @Override
        public String toString() {
            return title;
        }
    }

    @Override
    public void init(NbtCompound intent) {
        setDefaultWidth(W);
        setDefaultHeight(H);
        list = new ItemList<>(4, 20, LIST_W, 14);
        list.setItemClickListener((site, index, button) -> frame.loadWebsite(site.address()));
        addComponent(list);
        frame = new GitWebFrame(this, LIST_W + 8, 4, W - LIST_W - 12, H - 8);
        addComponent(frame);
        Button random = new Button(4, H - 20, 54, 16, "Random");
        random.setClickListener((x, y, b) -> {
            List<Site> all = list.getItems();
            if (all != null && !all.isEmpty()) {
                frame.loadWebsite(all.get(new Random().nextInt(all.size())).address());
            }
        });
        addComponent(random);
        Button home = new Button(62, H - 20, 54, 16, "Home");
        home.setClickListener((x, y, b) -> frame.loadWebsite("welcome.official"));
        addComponent(home);
        frame.loadWebsite("welcome.official");
        reload();
    }

    private void reload() {
        OmniNet.fetchFile("sites.json", text -> MinecraftClient.getInstance().execute(() -> {
            List<Site> sites = new ArrayList<>();
            try {
                JsonArray arr = JsonParser.parseString(text).getAsJsonObject().getAsJsonArray("sites");
                for (JsonElement e : arr) {
                    JsonObject o = e.getAsJsonObject();
                    sites.add(new Site(o.get("address").getAsString(), o.get("title").getAsString(), o.get("group").getAsString()));
                }
                status = sites.size() + " sites";
            } catch (Exception ex) {
                status = "Couldn't load the site list";
            }
            list.setItems(sites);
        }));
    }

    @Override
    public void render(DrawContext ctx, Laptop laptop, MinecraftClient mc, int x, int y, int mouseX, int mouseY, boolean active, float partialTicks) {
        ctx.fill(x, y, x + LIST_W + 6, y + H, 0xFF20242C);
        ctx.drawText(mc.textRenderer, status, x + 5, y + 7, 0xFFB8C2D0, false);
        super.render(ctx, laptop, mc, x, y, mouseX, mouseY, active, partialTicks);
    }

    @Override
    public void load(NbtCompound tag) {
    }

    @Override
    public void save(NbtCompound tag) {
    }
}
