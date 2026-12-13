package com.omninet.apps;

import com.ultreon.devices.api.app.Application;
import com.ultreon.devices.api.app.component.Button;
import com.ultreon.devices.api.app.component.TextArea;
import com.ultreon.devices.core.Laptop;
import com.ultreon.devices.programs.gitweb.component.GitWebFrame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.List;

/**
 * Site Builder: write a GitWeb page on the left and see it on the right as you type. It checks the page the same way
 * OmniNet does, and copies it to the clipboard ready to paste into your site's index file on GitHub.
 */
public class SiteBuilderApp extends Application {
    private static final int W = 362, H = 224, SPLIT = 176;
    private static final String[] TEMPLATES = {
            "#header\ntext=&f&lMy Site\nscale=3\npadding=8\n\n#paragraph\ntext=Hello! This is my site.\\nWrite anything here.\npadding=10\n\n"
                    + "#footer\ntitle=My Site\nsub-title=On OmniNet\nhome-page=welcome.official\ncolor=-15132391\n",
            "#banner\nimage=https://i.imgur.com/rIzqukr.png\ntext=&f&lMy Site\n\n#navigation\nitem-link-1=welcome.official\n"
                    + "item-label-1=Home\nitem-icon-1=HOME\nitem-link-2=start.omni\nitem-label-2=Make a site\nitem-icon-2=EDIT\n\n"
                    + "#paragraph\ntext=A page with a banner and buttons.\npadding=10\n",
            "#header\ntext=&f&lMy recipe\nscale=2\npadding=6\n\n#crafting\nslot-1={id:\"minecraft:oak_planks\",Count:1b}\n"
                    + "slot-2={id:\"minecraft:oak_planks\",Count:1b}\nslot-4={id:\"minecraft:oak_planks\",Count:1b}\n"
                    + "slot-5={id:\"minecraft:oak_planks\",Count:1b}\nslot-result={id:\"minecraft:crafting_table\",Count:1b}\n",
    };
    private TextArea editor;
    private GitWebFrame preview;
    private String status = "", shown = "", text = TEMPLATES[0];
    private int template, idle;
    private boolean ok = true;

    @Override
    public void init(NbtCompound intent) {
        setDefaultWidth(W);
        setDefaultHeight(H);
        editor = new TextArea(4, 22, SPLIT - 8, H - 40);
        editor.setWrapText(false);
        editor.setText(text);
        addComponent(editor);
        preview = new GitWebFrame(this, SPLIT, 4, W - SPLIT - 4, H - 22);
        addComponent(preview);
        button(4, 44, "Check", this::checkNow);
        button(50, 54, "Template", () -> {
            template = (template + 1) % TEMPLATES.length;
            editor.setText(TEMPLATES[template]);
        });
        button(106, 66, "Copy page", () -> {
            MinecraftClient.getInstance().keyboard.setClipboard(editor.getText());
            status = "Copied! Paste it into omni/yourname/index";
            ok = true;
        });
        refresh();
    }

    private void button(int x, int w, String label, Runnable click) {
        Button b = new Button(x, 4, w, 16, label);
        b.setClickListener((mx, my, mb) -> click.run());
        addComponent(b);
    }

    private void checkNow() {
        List<String> problems = PageChecker.check(editor.getText());
        ok = problems.isEmpty();
        status = ok ? "No problems found" : problems.get(0) + (problems.size() > 1 ? " (+" + (problems.size() - 1) + " more)" : "");
    }

    private void refresh() {
        shown = editor.getText();
        preview.loadRaw(shown);
        checkNow();
    }

    @Override
    public void onTick() {
        String now = editor.getText();
        if (!now.equals(shown)) {
            if (++idle >= 15) {                       // preview updates once you pause typing
                idle = 0;
                refresh();
                text = now;
                markDirty();
            }
        } else {
            idle = 0;
        }
    }

    @Override
    public void render(DrawContext ctx, Laptop laptop, MinecraftClient mc, int x, int y, int mouseX, int mouseY, boolean active, float partialTicks) {
        super.render(ctx, laptop, mc, x, y, mouseX, mouseY, active, partialTicks);
        String s = mc.textRenderer.trimToWidth(status, W - 8);
        ctx.drawText(mc.textRenderer, s, x + 4, y + H - 13, ok ? 0xFF7CFC9A : 0xFFFF8080, false);
    }

    @Override
    public void load(NbtCompound tag) {
        if (tag.contains("page")) {
            text = tag.getString("page");
            if (editor != null) {
                editor.setText(text);
            }
        }
    }

    @Override
    public void save(NbtCompound tag) {
        tag.putString("page", editor != null ? editor.getText() : text);
    }
}
