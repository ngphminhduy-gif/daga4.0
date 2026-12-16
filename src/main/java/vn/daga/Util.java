package vn.daga;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Util {
    private static final LegacyComponentSerializer LEG = LegacyComponentSerializer.legacyAmpersand();

    private Util() {}

    public static Component c(String s) {
        return LEG.deserialize(s).decoration(TextDecoration.ITALIC, false);
    }

    public static String money(long v) {
        return String.format(Locale.US, "%,d", v).replace(',', '.') + "đ";
    }

    /** Hỗ trợ 50k, 1m, 1.5m, 2tr, 1b, 1.000.000. Trả về -1 nếu sai. */
    public static long parseMoney(String in) {
        String s = in.trim().toLowerCase(Locale.ROOT).replace("đ", "").replace(",", ".");
        double mult = 1;
        if (s.endsWith("tr")) { mult = 1e6; s = s.substring(0, s.length() - 2); }
        else if (s.endsWith("k")) { mult = 1e3; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("m")) { mult = 1e6; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("b")) { mult = 1e9; s = s.substring(0, s.length() - 1); }
        if (mult == 1) s = s.replace(".", "");
        try {
            return Math.round(Double.parseDouble(s) * mult);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    public static void scale(org.bukkit.entity.Display d, float s) {
        d.setTransformation(new org.bukkit.util.Transformation(new org.joml.Vector3f(), new org.joml.AxisAngle4f(),
                new org.joml.Vector3f(s, s, s), new org.joml.AxisAngle4f()));
    }

    public static double r2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** Thanh dạng ||||||||||, phần đầy màu on, phần trống màu off. */
    public static String bar(double frac, int len, String on, String off) {
        int n = (int) Math.round(clamp(frac, 0, 1) * len);
        StringBuilder sb = new StringBuilder(on);
        for (int i = 0; i < len; i++) {
            if (i == n) sb.append(off);
            sb.append('|');
        }
        return sb.toString();
    }

    public static String mmss(int ticks) {
        int s = Math.max(0, ticks / 20);
        return String.format("%d:%02d", s / 60, s % 60);
    }

    public static ItemStack item(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        it.editMeta(me -> {
            me.displayName(c(name));
            if (lore.length > 0) {
                List<Component> l = new ArrayList<>();
                for (String s : lore) l.add(c(s));
                me.lore(l);
            }
        });
        return it;
    }
}
