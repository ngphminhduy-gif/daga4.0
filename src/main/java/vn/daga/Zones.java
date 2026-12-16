package vn.daga;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Hiển thị ranh giới sới kiểu claim đất: đá phát sáng ở 4 góc, khối vàng dọc cạnh (chỉ người đặt thấy). */
public final class Zones {
    private final DaGa p;
    private final Map<UUID, List<Location>> shown = new HashMap<>();
    private final Map<UUID, BukkitTask> tasks = new HashMap<>();

    public Zones(DaGa p) {
        this.p = p;
    }

    public void show(Player pl, Arena a) {
        hide(pl);
        World w = a.center.getWorld();
        if (w == null || w != pl.getWorld()) return;
        int cx = a.center.getBlockX(), cz = a.center.getBlockZ(), by = a.center.getBlockY() - 1;
        int r = (int) Math.round(a.radius);
        Map<Location, Material> marks = new LinkedHashMap<>();
        for (int i = -r; i <= r; i++) {
            boolean edgeMark = (i + r) % 3 == 0;
            boolean corner = Math.abs(i) == r;
            for (int s = -1; s <= 1; s += 2) {
                if (edgeMark || corner) {
                    put(marks, w, cx + i, cz + s * r, by, corner);
                    put(marks, w, cx + s * r, cz + i, by, corner);
                }
            }
        }
        List<Location> locs = new ArrayList<>(marks.keySet());
        for (var e : marks.entrySet()) pl.sendBlockChange(e.getKey(), e.getValue().createBlockData());
        shown.put(pl.getUniqueId(), locs);
        int secs = Math.max(5, p.getConfig().getInt("display.zone-seconds", 30));
        tasks.put(pl.getUniqueId(), Bukkit.getScheduler().runTaskLater(p, () -> hide(pl), secs * 20L));
        p.msg(pl, "&aRanh giới sới &6" + a.name + "&a: đá phát sáng = góc, khối vàng = cạnh (vuông " + (2 * r + 1) + "x" + (2 * r + 1)
                + " block, tâm là chỗ đặt sới). Tự ẩn sau " + secs + " giây, hoặc &e/dg arena hide&a.");
    }

    private void put(Map<Location, Material> marks, World w, int x, int z, int baseY, boolean corner) {
        Location l = new Location(w, x, surfaceY(w, x, z, baseY), z);
        Material m = corner ? Material.GLOWSTONE : Material.GOLD_BLOCK;
        if (!marks.containsKey(l) || corner) marks.put(l, m);
    }

    private int surfaceY(World w, int x, int z, int baseY) {
        for (int y = baseY + 3; y >= baseY - 6; y--) {
            if (w.getBlockAt(x, y, z).getType().isSolid() && !w.getBlockAt(x, y + 1, z).getType().isSolid()) return y;
        }
        return baseY;
    }

    public void hide(Player pl) {
        BukkitTask t = tasks.remove(pl.getUniqueId());
        if (t != null) t.cancel();
        List<Location> locs = shown.remove(pl.getUniqueId());
        if (locs == null || !pl.isOnline()) return;
        for (Location l : locs) pl.sendBlockChange(l, l.getBlock().getBlockData());
    }
}
