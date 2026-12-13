package com.omninet.apps;

import com.ultreon.devices.api.app.Application;
import com.ultreon.devices.api.app.component.Button;
import com.ultreon.devices.core.Laptop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

/** Calculator: + - * / and brackets, with the last answer kept for the next sum. Handy for stacks: try 64*27. */
public class CalculatorApp extends Application {
    private static final int W = 132, H = 160;
    private static final String[][] KEYS = {
            {"C", "(", ")", "<"},
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "=", "+"},
    };
    private String expr = "", result = "";

    @Override
    public void init(NbtCompound intent) {
        setDefaultWidth(W);
        setDefaultHeight(H);
        for (int r = 0; r < KEYS.length; r++) {
            for (int c = 0; c < 4; c++) {
                String k = KEYS[r][c];
                Button b = new Button(4 + c * 32, 38 + r * 24, 28, 20, k);
                b.setClickListener((mx, my, mb) -> press(k));
                addComponent(b);
            }
        }
    }

    private void press(String k) {
        switch (k) {
            case "C" -> {
                expr = "";
                result = "";
            }
            case "<" -> expr = expr.isEmpty() ? "" : expr.substring(0, expr.length() - 1);
            case "=" -> {
                try {
                    double v = new Parser(expr).parse();
                    result = format(v);
                    expr = result;
                } catch (Exception e) {
                    result = "Error";
                }
            }
            default -> {
                if (expr.length() < 40) {
                    expr += k;
                }
            }
        }
    }

    private static String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            return "Error";
        }
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        String s = String.format(java.util.Locale.ROOT, "%.6f", v).replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }

    @Override
    public void render(DrawContext ctx, Laptop laptop, MinecraftClient mc, int x, int y, int mouseX, int mouseY, boolean active, float partialTicks) {
        ctx.fill(x, y, x + W, y + H, 0xFF1B1F27);
        ctx.fill(x + 4, y + 4, x + W - 4, y + 32, 0xFF0D1015);
        super.render(ctx, laptop, mc, x, y, mouseX, mouseY, active, partialTicks);
        String e = mc.textRenderer.trimToWidth(new StringBuilder(expr).reverse().toString(), W - 14);
        e = new StringBuilder(e).reverse().toString();
        ctx.drawText(mc.textRenderer, e, x + W - 8 - mc.textRenderer.getWidth(e), y + 8, 0xFFB0B8C8, false);
        if (!result.isEmpty()) {
            String r = "= " + result;
            ctx.drawText(mc.textRenderer, r, x + W - 8 - mc.textRenderer.getWidth(r), y + 20, 0xFFFFFFFF, false);
        }
    }

    /** A small recursive-descent parser: expr = term (+|- term)*, term = factor (*|/ factor)*, factor = number | (expr) | -factor. */
    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) {
            this.s = s;
        }

        double parse() {
            double v = expr();
            if (i != s.length()) {
                throw new IllegalArgumentException();
            }
            return v;
        }

        private double expr() {
            double v = term();
            while (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) {
                v = s.charAt(i++) == '+' ? v + term() : v - term();
            }
            return v;
        }

        private double term() {
            double v = factor();
            while (i < s.length() && (s.charAt(i) == '*' || s.charAt(i) == '/')) {
                v = s.charAt(i++) == '*' ? v * factor() : v / factor();
            }
            return v;
        }

        private double factor() {
            if (i < s.length() && s.charAt(i) == '-') {
                i++;
                return -factor();
            }
            if (i < s.length() && s.charAt(i) == '(') {
                i++;
                double v = expr();
                if (i < s.length() && s.charAt(i) == ')') {
                    i++;
                }
                return v;
            }
            int start = i;
            while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) {
                i++;
            }
            return Double.parseDouble(s.substring(start, i));
        }
    }

    @Override
    public void load(NbtCompound tag) {
    }

    @Override
    public void save(NbtCompound tag) {
    }
}
