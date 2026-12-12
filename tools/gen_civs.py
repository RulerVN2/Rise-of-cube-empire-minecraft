#!/usr/bin/env python3
"""Sinh Civ.java, lang (civ + GUI) và ảnh xem trước bảng chọn civ. Chạy: python3 tools/gen_civs.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from aoe2_civs import CIVS

RES = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "lang")
JAVA = os.path.join(HERE, "..", "src", "main", "java", "com", "aoe2mod", "civ", "Civ.java")


def f(x): return f"{float(x)}D"


def gen_java():
    rows = []
    for c in CIVS:
        pl = ", ".join(f'new PlayerBonus("{a}", {f(v)}, {"true" if k == "mult" else "false"})' for a, v, k in c["player"])
        ub = ", ".join('new UnitBonus(Set.of(' + ", ".join(f'"{t}"' for t in u["tags"]) + f'), {f(u.get("hp", 0))}, '
                       f'{f(u.get("dmg", 0))}, {f(u.get("speed", 0))}, {f(u.get("armor", 0))}, '
                       f'{f(u.get("range", 0))}, {f(u.get("rate", 0))})' for u in c["units"])
        kit = ", ".join(f'new KitItem("{i}", {n})' for i, n in c["kit"])
        lk = ", ".join(f'"{x}"' for x in c.get("lacks", []))
        only = "null" if c.get("only") is None else "Set.of(" + ", ".join(f'"{x}"' for x in c["only"]) + ")"
        rows.append(f'    {c["id"].upper()}("{c["id"]}", 0x{c["color"]:06X},\n'
                    f'            List.of({pl}),\n            List.of({ub}),\n            List.of({kit}),\n            Set.of({lk}),\n            {only},\n            {"true" if c.get("playable", True) else "false"})')
    src = """package com.aoe2mod.civ;

import java.util.List;
import java.util.Set;

/** Nền văn minh. FILE SINH TỰ ĐỘNG từ tools/aoe2_civs.py bằng tools/gen_civs.py: đừng sửa tay. */
public enum Civ {
""" + ",\n".join(rows) + """;

    /** Bonus lên người chơi: thuộc tính (max_health, armor, movement_speed), lượng, mult=true là cộng theo tỉ lệ. */
    public record PlayerBonus(String attribute, double amount, boolean multiplier) {}

    /** Bonus lên lính có ít nhất một tag trùng. hp/dmg/speed là phân số; armor, range cộng thẳng; rate = bắn nhanh hơn. */
    public record UnitBonus(Set<String> tags, double hp, double dmg, double speed, double armor, double range, double rate) {
        public boolean matches(Set<String> unitTags) {
            boolean any = false;
            for (String t : tags) {
                if (t.startsWith("!")) { if (unitTags.contains(t.substring(1))) return false; }      // "!pike": loại đơn vị có tag này
                else if (unitTags.contains(t)) any = true;
            }
            return any;
        }
    }

    public record KitItem(String item, int count) {}

    public final String id;
    public final int color;
    public final List<PlayerBonus> player;
    public final List<UnitBonus> units;
    public final List<KitItem> kit;
    /** Đơn vị / công nghệ không có trong cây công nghệ của civ. */
    public final Set<String> lacks;
    /** Danh sách trắng (The Horde): nếu khác null, civ CHỈ có đúng những id này. */
    public final Set<String> only;
    /** false = phe đang làm dở: chưa được chọn ngẫu nhiên vào trận (vẫn chọn tay được để thử). */
    public final boolean playable;

    Civ(String id, int color, List<PlayerBonus> player, List<UnitBonus> units, List<KitItem> kit, Set<String> lacks, Set<String> only, boolean playable) {
        this.id = id;
        this.color = color;
        this.player = player;
        this.units = units;
        this.kit = kit;
        this.lacks = lacks;
        this.only = only;
        this.playable = playable;
    }

    /** Chọn ngẫu nhiên một civ đã chơi được (bỏ civ làm dở). */
    public static Civ random(java.util.Random r) {
        int n = 0;
        for (Civ c : values()) if (c.playable) n++;
        int k = r.nextInt(Math.max(1, n));
        for (Civ c : values()) if (c.playable && k-- == 0) return c;
        return values()[0];
    }

    /** Civ này có đơn vị / công nghệ `id` trong cây công nghệ không. */
    public boolean has(String id) { return !lacks.contains(id) && (only == null || only.contains(id)); }

    public static Civ byId(String id) {
        for (Civ c : values()) if (c.id.equals(id)) return c;
        return null;
    }
}
"""
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    open(JAVA, "w", encoding="utf-8").write(src)


ROLES = {   # nhãn phong cách chơi của từng civ (en, vi)
    "human": ("Economy and Gunpowder Civ", "Civ kinh tế và thuốc súng"),
    "nomad": ("Raider and Siege Civ", "Civ cướp bóc và công thành"),
    "horde": ("Swarm and Curse Civ", "Civ bầy đàn và nguyền rủa"),
}


def gen_lang():
    ui = {
        "en_us": {"key.categories.aoe2": "Rise of Cubic Empire", "key.aoe2.civ_menu": "Civilization menu", "key.aoe2.minimap_toggle": "Toggle minimap", "key.aoe2.minimap_zoom_in": "Minimap zoom in", "key.aoe2.minimap_zoom_out": "Minimap zoom out", "key.aoe2.minimap_lock": "Minimap lock centre", "key.aoe2.minimap_night": "Minimap night circles mode", "gui.aoe2.minimap.night.0": "Night circles: all", "gui.aoe2.minimap.night.1": "Night circles: no overlaps", "gui.aoe2.minimap.night.2": "Night circles: off",
                  "gui.aoe2.civ.title": "Choose your civilization", "gui.aoe2.civ.choose": "Choose",
                  "gui.aoe2.civ.current": "Current", "gui.aoe2.civ.bonuses": "Bonuses",
                  "gui.aoe2.civ.unique": "Unique unit: %s", "gui.aoe2.civ.close": "Close", "gui.aoe2.color": "Color:",
                  "message.aoe2.civ.chosen": "You are now playing %s.",
                  "message.aoe2.civ.reset": "Civilization of %s was reset.",
                  "message.aoe2.civ.unknown": "Unknown civilization: %s",
                  "message.aoe2.civ.none": "You have not chosen a civilization yet.",
                  "message.aoe2.civ.unavailable": "Your civilization cannot get this (not in its tech tree).",
                  "gui.aoe2.civ.unavailable": "Not in your civilization's tech tree"},
        "vi_vn": {"key.categories.aoe2": "Rise of Cubic Empire", "key.aoe2.civ_menu": "Bảng nền văn minh", "key.aoe2.minimap_toggle": "Bật/tắt minimap", "key.aoe2.minimap_zoom_in": "Phóng to minimap", "key.aoe2.minimap_zoom_out": "Thu nhỏ minimap", "key.aoe2.minimap_lock": "Khoá tâm minimap", "key.aoe2.minimap_night": "Chế độ vòng đêm trên minimap", "gui.aoe2.minimap.night.0": "Vòng đêm: tất cả", "gui.aoe2.minimap.night.1": "Vòng đêm: bỏ phần chồng nhau", "gui.aoe2.minimap.night.2": "Vòng đêm: tắt",
                  "gui.aoe2.civ.title": "Chọn nền văn minh", "gui.aoe2.civ.choose": "Chọn",
                  "gui.aoe2.civ.current": "Đang dùng", "gui.aoe2.civ.bonuses": "Bonus",
                  "gui.aoe2.civ.unique": "Đơn vị đặc biệt: %s", "gui.aoe2.civ.close": "Đóng", "gui.aoe2.color": "Màu:",
                  "message.aoe2.civ.chosen": "Bạn đang chơi %s.",
                  "message.aoe2.civ.reset": "Đã đặt lại nền văn minh của %s.",
                  "message.aoe2.civ.unknown": "Không có nền văn minh: %s",
                  "message.aoe2.civ.none": "Bạn chưa chọn nền văn minh.",
                  "message.aoe2.civ.unavailable": "Nền văn minh của bạn không có mục này (không nằm trong cây công nghệ).",
                  "gui.aoe2.civ.unavailable": "Không có trong cây công nghệ của civ"},
    }
    for name, lang in (("en_us", "en"), ("vi_vn", "vi")):
        p = os.path.join(RES, f"{name}.json")
        if name == "vi_vn": p = os.path.join(HERE, "lang_vi", "vi_vn.json")     # bản Việt cất ngoài mod
        d = json.load(open(p, encoding="utf-8")); d.update(ui[name])
        for k in [k for k in d if k.startswith("civ.aoe2.") and k.split(".")[2] not in {c["id"] for c in CIVS}]: del d[k]   # xóa civ cũ
        for c in CIVS:
            d[f"civ.aoe2.{c['id']}"] = c[lang]
            d[f"civ.aoe2.{c['id']}.unique"] = c[f"unique_{lang}"]
            d[f"civ.aoe2.{c['id']}.role"] = ROLES[c['id']][0 if lang == "en" else 1]
            d[f"civ.aoe2.{c['id']}.bonuses"] = "\n".join(c[f"lines_{lang}"])
        json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
        open(p, "a", encoding="utf-8").write("\n")


def _round_icon(i, out, K, N):
    """Khiên tròn cho Goths (ván xanh dương + chim đỏ + núm thép), Chinese (đỏ chấm + nút thắt vàng), Celts (ván xanh lục + triskele trắng)."""
    import math
    from PIL import Image, ImageDraw
    def Q(x, y): return (K * x, K * y)
    def circ(d, cx, cy, r, **kw): d.ellipse([K * (cx - r), K * (cy - r), K * (cx + r), K * (cy + r)], **kw)
    steel = (176, 182, 190, 255); dark = (30, 22, 12, 255)
    im = Image.new("RGBA", (N, N), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    face = Image.new("RGBA", (N, N), (0, 0, 0, 0)); f = ImageDraw.Draw(face)
    mask = Image.new("L", (N, N), 0); ImageDraw.Draw(mask).ellipse([K * 3.2, K * 3.2, K * 28.8, K * 28.8], fill=255)
    if i == "chinese":
        rim, base, dot = (212, 170, 70, 255), (168, 28, 26, 255), (206, 70, 40, 255)
        f.rectangle([0, 0, N, N], fill=base)
        for yy in range(0, 32):                                    # nền chấm nổi (đinh đồng)
            for xx in range(0, 32):
                if (xx + yy) % 2 == 0: f.ellipse([K * (xx + 0.2), K * (yy + 0.2), K * (xx + 0.8), K * (yy + 0.8)], fill=dot)
        gold = (240, 200, 70, 255); sh = (120, 70, 20, 255)
        def ring(cx, cy, r, col, w, arc=None):
            box = [K * (cx - r), K * (cy - r), K * (cx + r), K * (cy + r)]
            if arc is None: f.ellipse(box, outline=col, width=int(K * w))
            else: f.arc(box, arc[0], arc[1], fill=col, width=int(K * w))
        cs = ((16, 10.2, 270), (21.8, 16, 0), (16, 21.8, 90), (10.2, 16, 180))      # bốn vòng tròn (trên, phải, dưới, trái) đan vào nhau
        for cx, cy, _ in cs:
            ring(cx, cy, 4.6, sh, 2.6); ring(cx, cy, 4.6, gold, 1.5)
        for k, (cx, cy, st) in enumerate(cs):                      # đan trên-dưới: vẽ đè một cung của mỗi vòng lên vòng kế tiếp
            ring(cx, cy, 4.6, sh, 2.6, (st - 40, st + 40)); ring(cx, cy, 4.6, gold, 1.5, (st - 38, st + 38))
        dm = [(16, 12.2), (19.8, 16), (16, 19.8), (12.2, 16)]       # thoi nhỏ ở giữa
        f.line([Q(*q) for q in dm + [dm[0]]], fill=sh, width=int(K * 2.2), joint="curve")
        f.line([Q(*q) for q in dm + [dm[0]]], fill=gold, width=int(K * 1.2), joint="curve")
    elif i == "goths":
        rim, base, plank = (176, 182, 190, 255), (38, 108, 186, 255), (28, 84, 150, 255)
        f.rectangle([0, 0, N, N], fill=base)
        for x in (7.5, 11.5, 15.5, 19.5, 23.5): f.line([Q(x, 0), Q(x, 32)], fill=plank, width=K // 2)
        red, white = (196, 40, 40, 255), (240, 236, 232, 255)
        bird = [(16, 8.2), (19.5, 10.4), (26.5, 8.6), (25, 14), (21.5, 17.5), (19.2, 24.6), (16, 27.6), (12.8, 24.6), (10.5, 17.5), (7, 14), (5.5, 8.6), (12.5, 10.4)]
        f.polygon([Q(*q) for q in bird], fill=red)
        f.line([Q(*q) for q in bird + [bird[0]]], fill=white, width=int(K * 0.9), joint="curve")
        circ(f, 16, 7.2, 2.0, fill=red, outline=white, width=int(K * 0.8))                       # đầu chim
        f.polygon([Q(14.6, 6.4), Q(11.8, 5.2), Q(14.4, 8.0)], fill=white)                         # mỏ
        circ(f, 16, 15.6, 3.6, fill=steel, outline=(90, 96, 104, 255), width=int(K * 0.7))       # núm thép
        circ(f, 15.0, 14.6, 1.2, fill=(235, 238, 244, 255))
    elif i == "japanese":                                          # khiên trắng ngà, mặt trời đỏ với tia sáng (Hinomaru / Kyokujitsu)
        rim, base = (212, 170, 70, 255), (238, 232, 218, 255)
        f.rectangle([0, 0, N, N], fill=base)
        red = (176, 28, 40, 255)
        for k in range(16):                                        # 16 tia đỏ tỏa ra từ tâm
            a0 = k * math.pi / 8.0; a1 = a0 + math.pi / 16.0
            f.polygon([Q(16, 16), Q(16 + 20 * math.cos(a0), 16 + 20 * math.sin(a0)), Q(16 + 20 * math.cos(a1), 16 + 20 * math.sin(a1))], fill=red)
        circ(f, 16, 16, 7.4, fill=base)
        circ(f, 16, 16, 6.2, fill=red)
    elif i == "vikings":                                           # khiên tròn Bắc Âu: bốn phần tư xanh lục / kem, núm thép
        rim, base, cream = (176, 182, 190, 255), (47, 127, 111, 255), (232, 224, 198, 255)
        f.rectangle([0, 0, N, N], fill=base)
        f.rectangle([0, 0, K * 16, K * 16], fill=cream); f.rectangle([K * 16, K * 16, N, N], fill=cream)
        f.line([Q(16, 0), Q(16, 32)], fill=(40, 30, 20, 255), width=K // 2); f.line([Q(0, 16), Q(32, 16)], fill=(40, 30, 20, 255), width=K // 2)
        circ(f, 16, 16, 4.0, fill=steel, outline=(90, 96, 104, 255), width=int(K * 0.7))
        circ(f, 15.0, 15.0, 1.3, fill=(235, 238, 244, 255))
    else:                                                          # celts
        rim, base, plank = (190, 140, 60, 255), (46, 138, 62, 255), (30, 104, 46, 255)
        f.rectangle([0, 0, N, N], fill=base)
        for x in (7.5, 11.5, 15.5, 19.5, 23.5): f.line([Q(x, 0), Q(x, 32)], fill=plank, width=K // 2)
        white = (246, 246, 240, 255)
        for k in range(3):                                         # triskele: ba xoắn ốc trắng
            a0 = k * 2 * math.pi / 3 - math.pi / 2
            pts = []
            for t in range(0, 31):
                u = t / 30.0; ang = a0 + u * 3.0; r = 1.0 + u * 7.4
                pts.append(Q(16 + r * math.cos(ang), 16 + r * math.sin(ang)))
            f.line(pts, fill=white, width=int(K * 2.1), joint="curve")
            ex, ey = pts[-1]; f.ellipse([ex - K * 1.5, ey - K * 1.5, ex + K * 1.5, ey + K * 1.5], fill=white)
        circ(f, 16, 16, 1.7, fill=white)
    circ(d, 16, 16, 14.4, fill=dark)                               # viền ngoài tối
    circ(d, 16, 16, 13.6, fill=rim)                                # vành khiên
    im.paste(face, (0, 0), mask)
    circ(d, 16, 16, 12.8, outline=(0, 0, 0, 90), width=int(K * 0.5))
    im.resize((32, 32), Image.LANCZOS).save(os.path.join(out, i + ".png"))



def gen_icons():
    """Biểu tượng 32x32 cho mỗi civ: khiên màu civ + họa tiết riêng (vẽ ở 8x rồi thu nhỏ)."""
    from PIL import Image, ImageDraw
    out = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "gui", "civ")
    os.makedirs(out, exist_ok=True)
    K = 8; N = 32 * K
    def shade(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)
    art_dir = os.path.join(HERE, "art_civ")
    for civ in CIVS:
        native = os.path.join(art_dir, civ["id"] + "_native.png")
        if os.path.exists(native):                                 # icon 32x32 vẽ sẵn: chép thẳng
            Image.open(native).convert("RGBA").save(os.path.join(out, civ["id"] + ".png"))
            continue
        art = os.path.join(art_dir, civ["id"] + ".png")
        if os.path.exists(art):                                    # ảnh khiên do người dùng cung cấp (cắt tròn, thu về 32x32)
            src = Image.open(art).convert("RGBA"); w, h = src.size
            src = src.crop((int(w * 0.05), int(h * 0.04), int(w * 0.95), int(h * 0.94))).resize((32 * 4, 32 * 4), Image.LANCZOS)
            mask = Image.new("L", src.size, 0); ImageDraw.Draw(mask).ellipse([0, 0, src.width - 1, src.height - 1], fill=255)
            src.putalpha(mask)
            src.resize((32, 32), Image.LANCZOS).save(os.path.join(out, civ["id"] + ".png"))
            continue
        c = civ["color"]; base = ((c >> 16) & 255, (c >> 8) & 255, c & 255)
        im = Image.new("RGBA", (N, N), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
        def P(pts): return [(x * K, y * K) for x, y in pts]
        shield = [(4, 3), (28, 3), (28, 17), (22, 25), (16, 29), (10, 25), (4, 17)]
        d.polygon(P(shield), fill=(30, 22, 12, 255))
        inner = [(5.5, 4.5), (26.5, 4.5), (26.5, 16.5), (21.3, 23.8), (16, 27.3), (10.7, 23.8), (5.5, 16.5)]
        d.polygon(P(inner), fill=base + (255,))
        d.polygon(P([(5.5, 4.5), (16, 4.5), (16, 27.3), (10.7, 23.8), (5.5, 16.5)]), fill=shade(base, 0.82) + (255,))
        gold = (240, 208, 96, 255); white = (245, 240, 225, 255)
        i = civ["id"]
        if i == "britons":                       # khiên đỏ, ba sư tử vàng (huy hiệu Anh), viền thép
            d.polygon(P(shield), fill=(150, 156, 164, 255))
            d.polygon(P(inner), fill=(176, 28, 32, 255))
            d.polygon(P([(5.5, 4.5), (16, 4.5), (16, 27.3), (10.7, 23.8), (5.5, 16.5)]), fill=(150, 22, 28, 255))
            def lion(cx, cy, sc):
                sx = sc * 1.5; sy = sc * 0.8
                def Q(x, y): return (K * (cx + x * sx), K * (cy + y * sy))
                def E(x0, y0, x1, y1): a_, b_ = Q(x0, y0), Q(x1, y1); d.ellipse([a_[0], a_[1], b_[0], b_[1]], fill=gold)
                E(-4, -1.6, 3, 1.4)                                  # thân
                E(2, -3.6, 5, -0.6); E(1.6, -3.8, 4.4, -1.2)        # đầu + bờm
                d.polygon([Q(-3.5, 0), Q(-5, 3), Q(-3.8, 3), Q(-2.5, 1)], fill=gold)   # chân sau
                d.polygon([Q(2, 0.5), Q(3.8, 3), Q(2.6, 3), Q(1.2, 1)], fill=gold)    # chân trước
                d.polygon([Q(-3.5, -1), Q(-5.2, -3.5), Q(-4.2, -3.8), Q(-2.8, -1.6)], fill=gold)  # đuôi
                d.polygon([Q(4.2, -2.6), Q(6, -2.4), Q(4.4, -1.6)], fill=gold)          # miệng
            lion(15.5, 9.3, 1.0); lion(15.5, 15.6, 1.0); lion(15.5, 21.4, 0.8)
        elif i == "mongols":                     # khiên tròn xanh, trăng lưỡi liềm + mặt trời + ngọn lửa (Soyombo)
            d.rectangle([0, 0, N, N], fill=(0, 0, 0, 0))
            d.ellipse([K * 2, K * 2, K * 30, K * 30], fill=(150, 156, 164, 255))
            d.ellipse([K * 3.5, K * 3.5, K * 28.5, K * 28.5], fill=(40, 110, 190, 255))
            d.pieslice([K * 3.5, K * 3.5, K * 28.5, K * 28.5], 90, 270, fill=(34, 96, 170, 255))
            d.ellipse([K * 7.5, K * 14, K * 24.5, K * 29], fill=gold)                      # trăng lưỡi liềm (mở lên)
            d.ellipse([K * 8.8, K * 11.8, K * 23.2, K * 24.6], fill=(40, 110, 190, 255))
            d.pieslice([K * 8.8, K * 11.8, K * 23.2, K * 24.6], 90, 270, fill=(34, 96, 170, 255))
            d.ellipse([K * 13.6, K * 12, K * 18.4, K * 16.8], fill=gold)                    # mặt trời
            d.polygon(P([(16, 6), (17.4, 8.4), (16.6, 10.2), (16, 11.4), (15.4, 10.2), (14.6, 8.4)]), fill=gold)  # lửa giữa
            d.polygon(P([(12, 8), (13.6, 9.2), (13.8, 11.2), (12.4, 10.6), (11.4, 9.4)]), fill=gold)             # lửa trái
            d.polygon(P([(20, 8), (18.4, 9.2), (18.2, 11.2), (19.6, 10.6), (20.6, 9.4)]), fill=gold)             # lửa phải
            d.ellipse([K * 2, K * 2, K * 30, K * 30], outline=(30, 22, 12, 255), width=K)
            im.resize((32, 32), Image.LANCZOS).save(os.path.join(out, i + ".png"))
            continue
        elif i == "franks":                      # khiên xanh, ba hoa bách hợp vàng (2 trên, 1 dưới), viền thép
            d.polygon(P(shield), fill=(150, 156, 164, 255))
            d.polygon(P(inner), fill=(36, 82, 168, 255))
            d.polygon(P([(5.5, 4.5), (16, 4.5), (16, 27.3), (10.7, 23.8), (5.5, 16.5)]), fill=(28, 66, 140, 255))
            def fleur(cx, cy, sc):
                def Q(x, y): return (K * (cx + x * sc), K * (cy + y * sc))
                def E(x0, y0, x1, y1): a_, b_ = Q(x0, y0), Q(x1, y1); d.ellipse([a_[0], a_[1], b_[0], b_[1]], fill=gold)
                E(-1.1, -5, 1.1, 1.5)                                    # cánh giữa
                d.polygon([Q(0, -6.2), Q(1.2, -4), Q(-1.2, -4)], fill=gold)
                E(-4.4, -3.2, -1.4, 1.8); E(1.4, -3.2, 4.4, 1.8)       # hai cánh bên
                d.polygon([Q(-4.3, -1.2), Q(-3, -3.2), Q(-1.6, -0.6)], fill=gold)
                d.polygon([Q(4.3, -1.2), Q(3, -3.2), Q(1.6, -0.6)], fill=gold)
                d.rectangle([Q(-3.8, 1.6)[0], Q(-3.8, 1.6)[1], Q(3.8, 2.8)[0], Q(3.8, 2.8)[1]], fill=gold)   # đai
                d.polygon([Q(-1.1, 2.8), Q(1.1, 2.8), Q(2, 5.5), Q(0, 4.6), Q(-2, 5.5)], fill=gold)         # chân
            fleur(10.8, 10.2, 0.85); fleur(21.2, 10.2, 0.85); fleur(16, 19.2, 0.8)
        elif i == "byzantines":                  # khiên đỏ hình mũi nhọn, thập tự vàng, bốn chữ B
            d.rectangle([0, 0, N, N], fill=(0, 0, 0, 0))
            kite = [(6, 3), (26, 3), (27, 11), (24, 20), (16, 29), (8, 20), (5, 11)]
            kin = [(7.5, 4.5), (24.5, 4.5), (25.5, 11), (22.8, 19.3), (16, 27), (9.2, 19.3), (6.5, 11)]
            d.polygon(P(kite), fill=(150, 156, 164, 255))
            d.polygon(P(kin), fill=(178, 34, 34, 255))
            d.polygon(P([(7.5, 4.5), (16, 4.5), (16, 27), (9.2, 19.3), (6.5, 11)]), fill=(146, 24, 28, 255))
            d.rectangle([K * 14.6, K * 4.5, K * 17.4, K * 27], fill=gold)      # thập tự
            d.rectangle([K * 6.5, K * 10.4, K * 25.5, K * 13.2], fill=gold)
            d.line([K * 14.6, K * 4.5, K * 14.6, K * 27], fill=(120, 80, 20, 255), width=3)
            def beta(cx, cy, flip):
                sgn = -1 if flip else 1
                def X(x): return K * (cx + sgn * x)
                d.line([X(-1.2), K * (cy - 3), X(-1.2), K * (cy + 3)], fill=gold, width=K)
                for oy, r in ((-1.5, 1.5), (1.6, 1.7)):
                    x0, x1 = sorted((X(-1.2), X(1.8)))
                    d.ellipse([x0, K * (cy + oy - r), x1 + 0.4 * K, K * (cy + oy + r)], outline=gold, width=int(K * 0.8))
            beta(10.5, 7.6, False); beta(21.5, 7.6, True); beta(10.8, 17, False); beta(21.2, 17, True)
            d.line(P(kite + [kite[0]]), fill=(30, 22, 12, 255), width=K)
            im.resize((32, 32), Image.LANCZOS).save(os.path.join(out, i + ".png"))
            continue
        elif i in ("chinese", "goths", "celts", "japanese", "vikings"):           # khiên tròn theo hình tham khảo của người dùng
            _round_icon(i, out, K, N)
            continue
        d.line(P(shield + [shield[0]]), fill=(30, 22, 12, 255), width=K)
        im.resize((32, 32), Image.LANCZOS).save(os.path.join(out, i + ".png"))


if __name__ == "__main__":
    gen_java(); gen_lang(); print("ok: civs (gen_icons bỏ qua: icon civ làm tay từ v5xx)")
