package vn.daga;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public final class Commands implements CommandExecutor, TabCompleter {
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_\\-]{1,24}");
    private final DaGa p;

    public Commands(DaGa p) {
        this.p = p;
    }

    private void m(CommandSender s, String t) {
        s.sendMessage(Util.c(p.prefix() + t));
    }

    private boolean admin(CommandSender s) {
        if (s.hasPermission("dagaga.admin")) return true;
        m(s, "&cBạn không có quyền.");
        return false;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (a.length == 0 || a[0].equalsIgnoreCase("help")) {
            help(s);
            return true;
        }
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "cuoc" -> bet(s, a);
            case "ga" -> myChickens(s);
            case "arena" -> {
                if (admin(s)) arena(s, a);
            }
            case "give" -> {
                if (admin(s)) give(s, a);
            }
            case "hoisuc" -> {
                if (admin(s)) rest(s, a);
            }
            case "gaxem" -> {
                if (admin(s)) gaxem(s, a);
            }
            case "trave" -> {
                if (admin(s)) trave(s, a);
            }
            case "bxh" -> {
                if (admin(s)) bxh(s, a);
            }
            case "reload" -> {
                if (admin(s)) {
                    p.reloadConfig();
                    p.loadBreeds();
                    m(s, "&aĐã nạp lại config.");
                }
            }
            default -> help(s);
        }
        return true;
    }

    private void help(CommandSender s) {
        m(s, "&6Lệnh người chơi:");
        s.sendMessage(Util.c("&e/dg cuoc &7- mở bảng cược của sới gần nhất"));
        s.sendMessage(Util.c("&e/dg cuoc <do|xanh> <số tiền> &7- cược nhanh (vd 50k, 1m)"));
        s.sendMessage(Util.c("&e/dg ga &7- danh sách gà của bạn"));
        if (s.hasPermission("dagaga.admin")) {
            s.sendMessage(Util.c("&6Lệnh admin:"));
            s.sendMessage(Util.c("&e/dg arena create <tên> <pvp|ao|pve> &7- tạo sới tại chỗ đứng"));
            s.sendMessage(Util.c("&e/dg arena <setcenter|setholo|setdealer> <tên> &7- đặt vị trí"));
            s.sendMessage(Util.c("&e/dg arena show|hide <tên> &7- hiện/ẩn ranh giới sới (như claim đất); &e/dg arena delete <tên> &7- xoá sới"));
            s.sendMessage(Util.c("&e/dg hoisuc <min> [max] &7- thời gian gà nghỉ sau trận (ngày Minecraft, hoặc ghi 10p = 10 phút thật)"));
            s.sendMessage(Util.c("&e/dg arena <setradius> <tên> <số> | start | stop | delete | info | list"));
            s.sendMessage(Util.c("&e/dg give <người chơi> <giống> [số lượng] &7- đưa trứng gà (cho chợ gọi)"));
            s.sendMessage(Util.c("&e/dg gaxem <người chơi> &7- xem gà của người chơi; &e/dg trave <mã gà> &7- cấp lại vật phẩm gà"));
            s.sendMessage(Util.c("&e/dg bxh <set|remove> &7- bảng xếp hạng; &e/dg reload"));
        }
    }

    // ---------------------------------------------------------------- người chơi

    private Arena nearest(Player pl, boolean needBetting) {
        Arena best = null;
        double bd = Double.MAX_VALUE;
        for (Arena a : p.arenas.values()) {
            if (a.match == null || a.center.getWorld() != pl.getWorld()) continue;
            if (needBetting && a.match.phase != Match.Phase.BETTING) continue;
            double d = a.center.distance(pl.getLocation());
            if (d <= a.radius + 60 && d < bd) {
                bd = d;
                best = a;
            }
        }
        return best;
    }

    private void bet(CommandSender s, String[] a) {
        if (!(s instanceof Player pl)) {
            m(s, "Chỉ người chơi dùng được.");
            return;
        }
        if (a.length == 1) {
            Arena ar = nearest(pl, false);
            if (ar == null) m(pl, "&eKhông có sới nào đang có trận gần bạn. Hãy lại gần sới hoặc bấm vào Chủ sới.");
            else p.gui.openBet(pl, ar);
            return;
        }
        if (a.length < 3) {
            m(pl, "&eDùng: /dg cuoc <do|xanh> <số tiền>");
            return;
        }
        int side;
        switch (a[1].toLowerCase(Locale.ROOT)) {
            case "do", "đỏ", "red" -> side = 0;
            case "xanh", "blue" -> side = 1;
            default -> {
                m(pl, "&eChọn &cdo &ehoặc &9xanh&e.");
                return;
            }
        }
        long amount = Util.parseMoney(a[2]);
        if (amount <= 0) {
            m(pl, "&cSố tiền không hợp lệ.");
            return;
        }
        Arena ar = nearest(pl, true);
        if (ar == null) {
            m(pl, "&eKhông có sới nào đang nhận cược gần bạn.");
            return;
        }
        String err = ar.match.bet(pl, side, amount);
        if (err != null) m(pl, "&c" + err);
        else m(pl, "&aĐã cược " + Util.money(amount) + " cho " + (side == 0 ? "&cĐỎ" : "&9XANH") + " &a(" + ar.match.f[side].name
                + "). Tổng cược của bạn: " + Util.money(ar.match.myBet(pl)));
    }

    private void myChickens(CommandSender s) {
        if (!(s instanceof Player pl)) return;
        int n = 0;
        for (ChickenData d : p.store.chickens.values()) {
            if (!d.owner.equals(pl.getUniqueId())) continue;
            n++;
            s.sendMessage(Util.c("&e" + d.name + " &7(" + Util.r2(d.weight) + "kg, " + d.state.name().toLowerCase(Locale.ROOT) + ") &8mã " + d.id.toString().substring(0, 8)
                    + " &7thắng/thua " + d.wins + "/" + d.losses));
        }
        if (n == 0) m(s, "&eBạn chưa có gà nào. Mua trứng gà chiến ở chợ.");
    }

    // ---------------------------------------------------------------- admin

    private void give(CommandSender s, String[] a) {
        if (a.length < 3) {
            m(s, "&eDùng: /dg give <người chơi> <giống> [số lượng]  (giống: " + String.join(", ", p.breeds.keySet()) + ")");
            return;
        }
        Player t = Bukkit.getPlayerExact(a[1]);
        if (t == null) {
            m(s, "&cNgười chơi không online.");
            return;
        }
        if (!p.breeds.containsKey(a[2])) {
            m(s, "&cGiống không tồn tại. Có: " + String.join(", ", p.breeds.keySet()));
            return;
        }
        int n = 1;
        if (a.length > 3) {
            try {
                n = Math.max(1, Math.min(64, Integer.parseInt(a[3])));
            } catch (NumberFormatException ignored) {
            }
        }
        for (var left : t.getInventory().addItem(p.eggItem(a[2], n)).values()) t.getWorld().dropItemNaturally(t.getLocation(), left);
        m(s, "&aĐã đưa " + n + " trứng " + p.breeds.get(a[2]).name + " cho " + t.getName() + ".");
    }

    private void gaxem(CommandSender s, String[] a) {
        if (a.length < 2) {
            m(s, "&eDùng: /dg gaxem <người chơi>");
            return;
        }
        UUID u = Bukkit.getOfflinePlayer(a[1]).getUniqueId();
        int n = 0;
        for (ChickenData d : p.store.chickens.values()) {
            if (!d.owner.equals(u)) continue;
            n++;
            s.sendMessage(Util.c("&e" + d.name + " &7(" + d.breed + ", " + Util.r2(d.weight) + "kg, " + d.state.name().toLowerCase(Locale.ROOT)
                    + ") &8mã &f" + d.id));
        }
        if (n == 0) m(s, "&eNgười này chưa có gà.");
    }

    private void trave(CommandSender s, String[] a) {
        if (a.length < 2) {
            m(s, "&eDùng: /dg trave <mã gà>");
            return;
        }
        ChickenData found = null;
        for (ChickenData d : p.store.chickens.values()) if (d.id.toString().startsWith(a[1])) found = d;
        if (found == null) {
            m(s, "&cKhông tìm thấy gà.");
            return;
        }
        if (found.state == ChickenData.State.FIGHTING || found.state == ChickenData.State.QUEUED) {
            m(s, "&cGà đang trong sới, chưa cấp lại được.");
            return;
        }
        if (found.entityId != null) {
            var e = Bukkit.getEntity(found.entityId);
            if (e != null) e.remove();
        }
        p.deliver(found);
        m(s, "&aĐã cấp lại vật phẩm cho chủ gà (hoặc chờ khi họ đăng nhập). Vật phẩm cũ (nếu còn) sẽ vô hiệu.");
    }

    /** /dg hoisuc <min> [max]: số ngày Minecraft (1 ngày = 20 phút thật), hoặc hậu tố p = phút thật. */
    private void rest(CommandSender s, String[] a) {
        var c = p.getConfig();
        double curLo = c.getDouble("rest.min-days", 1), curHi = c.getDouble("rest.max-days", 2);
        if (a.length < 2) {
            m(s, "&7Gà nghỉ sau trận thắng: &f" + curLo + " đến " + curHi + " ngày MC &7(~" + Util.r2(curLo * 20) + " đến " + Util.r2(curHi * 20)
                    + " phút thật, vẫn đếm khi chủ offline). Đổi: &e/dg hoisuc <min> [max] &7(vd 0.5 1 hoặc 10p 20p)");
            return;
        }
        double lo = parseRest(a[1]);
        double hi = a.length > 2 ? parseRest(a[2]) : lo;
        if (lo < 0 || hi < lo) {
            m(s, "&cGiá trị không hợp lệ (min phải nhỏ hơn hoặc bằng max). Ví dụ: /dg hoisuc 1 2  hoặc  /dg hoisuc 10p 20p");
            return;
        }
        c.set("rest.min-days", lo);
        c.set("rest.max-days", hi);
        p.saveConfig();
        m(s, "&aGà thắng sẽ nghỉ &f" + Util.r2(lo) + " đến " + Util.r2(hi) + " ngày MC &a(~" + Util.r2(lo * 20) + " đến " + Util.r2(hi * 20)
                + " phút thật). Áp dụng cho trận kế tiếp.");
    }

    private double parseRest(String t) {
        try {
            String x = t.toLowerCase(Locale.ROOT);
            if (x.endsWith("p")) return Double.parseDouble(x.substring(0, x.length() - 1)) / 20.0;
            return Double.parseDouble(x);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void bxh(CommandSender s, String[] a) {
        if (a.length < 2) {
            m(s, "&eDùng: /dg bxh <set|remove>");
            return;
        }
        if (a[1].equalsIgnoreCase("set") && s instanceof Player pl) {
            p.store.bxh = pl.getLocation().add(0, 2, 0);
            p.store.dirty = true;
            p.updateBxh();
            m(s, "&aĐã đặt bảng xếp hạng.");
        } else if (a[1].equalsIgnoreCase("remove")) {
            p.removeBxh();
            m(s, "&aĐã xoá bảng xếp hạng.");
        }
    }

    private void arena(CommandSender s, String[] a) {
        if (a.length < 2) {
            help(s);
            return;
        }
        String sub = a[1].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            if (p.arenas.isEmpty()) m(s, "&eChưa có sới nào.");
            for (Arena ar : p.arenas.values())
                s.sendMessage(Util.c("&e" + ar.name + " &7- " + ar.type.label + " &7- " + (ar.enabled ? "&amở" : "&cđóng")));
            return;
        }
        if (a.length < 3) {
            m(s, "&eThiếu tên sới.");
            return;
        }
        String name = a[2];
        if (sub.equals("create")) {
            if (!(s instanceof Player pl)) return;
            if (!NAME.matcher(name).matches()) {
                m(s, "&cTên sới chỉ gồm chữ, số, _ và -.");
                return;
            }
            if (p.arenas.containsKey(name)) {
                m(s, "&cSới đã tồn tại.");
                return;
            }
            if (a.length < 4) {
                m(s, "&eDùng: /dg arena create <tên> <pvp|ao|pve>");
                return;
            }
            Arena.Type t = switch (a[3].toLowerCase(Locale.ROOT)) {
                case "pvp" -> Arena.Type.PVP;
                case "ao", "virtual" -> Arena.Type.VIRTUAL;
                case "pve" -> Arena.Type.PVE;
                default -> null;
            };
            if (t == null) {
                m(s, "&cLoại sới: pvp, ao hoặc pve.");
                return;
            }
            Arena ar = new Arena(p, name, t, pl.getLocation());
            p.arenas.put(name, ar);
            p.store.dirty = true;
            p.zones.show(pl, ar);
            m(s, "&aĐã tạo sới &6" + name + " &a(" + t.label + ") tại chỗ bạn đứng, bán kính 5. Đặt bảng/Chủ sới bằng setholo và setdealer, rồi /dg arena start " + name + ".");
            return;
        }
        Arena ar = p.arenas.get(name);
        if (ar == null) {
            m(s, "&cKhông có sới " + name + ".");
            return;
        }
        switch (sub) {
            case "setcenter" -> {
                if (s instanceof Player pl) {
                    ar.center = pl.getLocation().clone();
                    p.store.dirty = true;
                    m(s, "&aĐã đặt tâm sới.");
                    p.zones.show(pl, ar);
                }
            }
            case "setholo" -> {
                if (s instanceof Player pl) {
                    ar.holo = pl.getLocation().clone().add(0, 2.5, 0);
                    p.store.dirty = true;
                    m(s, "&aĐã đặt bảng tỉ số cao hơn chỗ bạn đứng 2,5 block (cập nhật trong giây lát). Nếu chưa vừa ý, đứng chỗ khác và gõ lại.");
                }
            }
            case "setdealer" -> {
                if (s instanceof Player pl) {
                    ar.removeEntities();
                    ar.dealer = pl.getLocation().clone();
                    p.store.dirty = true;
                    if (ar.enabled) {
                        ar.ensureEntities();
                        m(s, "&aĐã đặt Chủ sới.");
                    } else {
                        m(s, "&aĐã lưu vị trí Chủ sới. Sới đang đóng nên chưa hiện, gõ &e/dg arena start " + name + " &ađể mở.");
                    }
                }
            }
            case "setradius" -> {
                try {
                    ar.radius = Math.max(3, Double.parseDouble(a[3]));
                    p.store.dirty = true;
                    m(s, "&aBán kính sới: " + ar.radius);
                    if (s instanceof Player pl) p.zones.show(pl, ar);
                } catch (Exception ex) {
                    m(s, "&eDùng: /dg arena setradius <tên> <số>");
                }
            }
            case "show" -> {
                if (s instanceof Player pl) p.zones.show(pl, ar);
            }
            case "hide" -> {
                if (s instanceof Player pl) p.zones.hide(pl);
            }
            case "start" -> {
                ar.start();
                ar.ensureEntities();
                ar.refreshDisplay();
                m(s, "&aSới " + name + " đã mở.");
            }
            case "stop" -> {
                ar.stop();
                m(s, "&eSới " + name + " đã đóng, trận đang diễn ra (nếu có) bị huỷ và hoàn cược.");
            }
            case "delete" -> {
                ar.stop();
                ar.removeEntities();
                p.arenas.remove(name);
                p.store.dirty = true;
                m(s, "&aĐã xoá sới " + name + ".");
            }
            case "info" -> {
                s.sendMessage(Util.c("&6Sới " + name + " &7- " + ar.type.label + " - " + (ar.enabled ? "&amở" : "&cđóng")));
                s.sendMessage(Util.c("&7Tâm: " + Store.locToString(ar.center) + " | bán kính " + ar.radius));
                s.sendMessage(Util.c("&7Chủ sới: " + Store.locToString(ar.dealer)));
                s.sendMessage(Util.c("&7Hàng chờ: " + ar.queue.size() + " | Trận: " + (ar.match == null ? "không" : "#" + ar.match.id + " " + ar.match.phase)));
            }
            default -> help(s);
        }
    }

    // ---------------------------------------------------------------- tab

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String label, String[] a) {
        List<String> out = new ArrayList<>();
        if (a.length == 1) {
            out.addAll(List.of("cuoc", "ga", "help"));
            if (s.hasPermission("dagaga.admin")) out.addAll(List.of("arena", "give", "gaxem", "trave", "bxh", "hoisuc", "reload"));
        } else if (a.length == 2 && a[0].equalsIgnoreCase("arena")) {
            out.addAll(List.of("create", "setcenter", "setholo", "setdealer", "setradius", "show", "hide", "start", "stop", "delete", "info", "list"));
        } else if (a.length == 2 && a[0].equalsIgnoreCase("cuoc")) {
            out.addAll(List.of("do", "xanh"));
        } else if (a.length == 2 && a[0].equalsIgnoreCase("bxh")) {
            out.addAll(List.of("set", "remove"));
        } else if (a.length == 3 && a[0].equalsIgnoreCase("arena") && !a[1].equalsIgnoreCase("create")) {
            out.addAll(p.arenas.keySet());
        } else if (a.length == 4 && a[0].equalsIgnoreCase("arena") && a[1].equalsIgnoreCase("create")) {
            out.addAll(List.of("pvp", "ao", "pve"));
        } else if (a.length == 3 && a[0].equalsIgnoreCase("give")) {
            out.addAll(p.breeds.keySet());
        }
        String last = a[a.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(x -> !x.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}
