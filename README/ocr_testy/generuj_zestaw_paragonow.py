import argparse
import json
import os
import random
from datetime import datetime, timedelta
import cv2
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont


def get_monospace_font(size: int) -> ImageFont.FreeTypeFont:
    for path in ("consola.ttf", "DejaVuSansMono.ttf", "LiberationMono-Regular.ttf", "cour.ttf"):
        try:
            return ImageFont.truetype(path, size)
        except IOError:
            continue
    return ImageFont.load_default()


STATIONS = ["ORLEN", "BP", "CIRCLE_K", "MOYA", "SHELL", "GREENWAY_EV"]

CITIES = [
    ("00-010 WARSZAWA", "UL. PATRIOTÓW 107"),
    ("30-001 KRAKÓW", "UL. KRAKOWSKA 112"),
    ("35-001 RZESZÓW", "AL. POWSTAŃCÓW WARSZAWY 18"),
    ("50-001 WROCŁAW", "UL. KARKONOSKA 45"),
    ("60-001 POZNAŃ", "UL. GŁOGOWSKA 214"),
    ("80-001 GDAŃSK", "AL. GRUNWALDZKA 301"),
]

EXTRAS = [
    ("HOT DOG MAX", 1, 9.99),
    ("ZAPIEKANKA Z SEREM", 1, 13.50),
    ("KAWA LATTE", 2, 11.99),
    ("PŁYN DO SPRYSKIWACZY 4L", 1, 24.99),
    ("PŁYN ZIMOWY 5L", 1, 29.99),
    ("MYJNIA PROGRAM PREMIUM", 1, 34.99),
    ("OLEJ SILNIKOWY 5W30 1L", 1, 49.99),
    ("WODA MINERALNA 0.5L", 2, 4.50),
    ("BATON PROTEINOWY", 2, 6.49),
    ("ŻARÓWKA H7 12V", 1, 22.90),
]

PROMOS = [
    ("RABAT VITAY -0,30/L", -10.00),
    ("PROMOCJA KLUBOWA", -8.50),
    ("OPUST PALIWOWY", -12.00),
    ("RABAT ZESTAW KAWA+HOTDOG", -4.00),
]

BUYER_NIPS = ["813-34-56-789", "525-24-11-009", "677-19-88-321", "954-27-10-442"]


def fmt_num(val: float, decimals: int, use_comma: bool) -> str:
    s = f"{val:.{decimals}f}"
    return s.replace(".", ",") if use_comma else s


def pick_fuel_item(station: str, rng: random.Random, force_second_kind: bool = False) -> dict:
    if station == "GREENWAY_EV" and not force_second_kind:
        amt = round(rng.uniform(12.0, 68.0), 2)
        prc = round(rng.uniform(1.89, 3.29), 2)
        name = rng.choice(["Energia DC 150kW", "Energia AC 22kW", "Ładowanie DC"])
        return {"name": name, "amount": amt, "price": prc, "total": round(amt * prc, 2), "dec": 2, "unit": " kWh"}

    dec = 3 if (station == "CIRCLE_K" or rng.random() < 0.25) else 2
    amt = round(rng.uniform(12.0, 62.0), dec)
    if force_second_kind or (station == "MOYA" and rng.random() < 0.35):
        if rng.random() < 0.6:
            name = rng.choice(["LPG AUTOGAZ", "GAZ LPG"])
            prc = round(rng.uniform(2.65, 3.19), 2)
        else:
            name = rng.choice(["PB 95", "ON VERVA", "EUROSUPER 95D(6)"])
            prc = round(rng.uniform(5.85, 6.95), 2)
    elif rng.random() < 0.45:
        name = {
            "ORLEN": rng.choice(["ON VERVA", "EFECTA DIESEL"]),
            "BP": rng.choice(["ON Ultimate", "Diesel"]),
            "CIRCLE_K": rng.choice(["milesPlus Diesel", "miles Diesel"]),
            "MOYA": rng.choice(["ON MOYA POWER", "Olej napędowy"]),
            "SHELL": rng.choice(["Shell V-Power Diesel", "FuelSave Diesel"]),
            "GREENWAY_EV": "Energia DC 150kW",
        }[station]
        prc = round(rng.uniform(5.99, 7.19), 2)
    else:
        name = {
            "ORLEN": rng.choice(["EUROSUPER 95D(6)", "VERVA 98"]),
            "BP": rng.choice(["Pb95 Ultimate", "Pb98 Ultimate"]),
            "CIRCLE_K": rng.choice(["MILES 95", "MILESPLUS 98"]),
            "MOYA": rng.choice(["PB 95", "PB 98"]),
            "SHELL": rng.choice(["Shell V-Power 95", "FuelSave 95"]),
            "GREENWAY_EV": "Energia AC 22kW",
        }[station]
        prc = round(rng.uniform(5.79, 6.99), 2)
    unit = " l" if (station == "SHELL" or rng.random() < 0.25) else ""
    return {"name": name, "amount": amt, "price": prc, "total": round(amt * prc, 2), "dec": dec, "unit": unit}


def build_receipt_data(station: str, rng: random.Random) -> dict:
    city, street = rng.choice(CITIES)
    dt = datetime(2025, 1, 1) + timedelta(
        days=rng.randint(0, 680),
        hours=rng.randint(6, 22),
        minutes=rng.randint(0, 59),
    )
    dt_str = dt.strftime("%d-%m-%Y %H:%M") if station == "ORLEN" else dt.strftime("%Y-%m-%d %H:%M")
    use_comma = station in ("BP", "MOYA", "SHELL", "GREENWAY_EV") or (station == "ORLEN" and rng.random() < 0.25)

    fuels = [pick_fuel_item(station, rng, force_second_kind=False)]
    if station != "GREENWAY_EV" and rng.random() < 0.28:
        second = pick_fuel_item(station, rng, force_second_kind=True)
        # Ensure second fuel looks distinct (different amount/name)
        if abs(second["amount"] - fuels[0]["amount"]) < 1.0:
            second["amount"] = round(second["amount"] + 5.25, second["dec"])
            second["total"] = round(second["amount"] * second["price"], 2)
        fuels.append(second)

    extra_items = rng.sample(EXTRAS, k=rng.randint(1, 3)) if rng.random() < 0.50 else []
    promo = rng.choice(PROMOS) if rng.random() < 0.20 else None
    is_invoice = rng.random() < 0.20

    fuel_sum = sum(f["total"] for f in fuels)
    extras_sum = sum(round(q * p, 2) for _, q, p in extra_items)
    promo_val = promo[1] if promo else 0.0
    receipt_total = round(max(1.0, fuel_sum + extras_sum + promo_val), 2)
    netto = round(receipt_total / 1.23, 2)
    vat = round(receipt_total - netto, 2)

    sep_char = rng.choice(["*", "x", "×"]) if station != "ORLEN" else rng.choice(["*", " x "])
    sep = f" {sep_char} " if (sep_char in ("*", "x", "×") and rng.random() < 0.5) else sep_char

    rec_tot_s = fmt_num(receipt_total, 2, use_comma)
    vat_s = fmt_num(vat, 2, use_comma)

    headers = {
        "ORLEN": [
            ("ORLEN S.A.", "big", "center"),
            ("Polski Koncern Naftowy ORLEN S.A.", "reg", "center"),
            ("09-411 PŁOCK, UL. CHEMIKÓW 7", "reg", "center"),
            (f"STACJA PALIW NR {rng.randint(100, 1999):04d}", "reg", "center"),
            (f"{street}, {city}", "reg", "center"),
            ("NIP: 774-00-01-454", "reg", "center"),
        ],
        "BP": [
            ("BP EUROPA SE", "big", "center"),
            (f"STACJA BP NR {rng.randint(100, 999)}", "reg", "center"),
            (f"{street}, {city}", "reg", "center"),
            ("NIP: 526-02-01-688", "reg", "center"),
        ],
        "CIRCLE_K": [
            ("Circle K Polska Sp. z o.o.", "big", "center"),
            (f"STACJA {rng.randint(1000, 9999)}", "reg", "center"),
            (f"{street}, {city}", "reg", "center"),
            ("NIP: 521-10-33-286", "reg", "center"),
        ],
        "MOYA": [
            ("ANWIM S.A. - STACJA MOYA", "big", "center"),
            (f"STACJA MOYA NR {rng.randint(10, 499)}", "reg", "center"),
            (f"{street}, {city}", "reg", "center"),
            ("NIP: 525-10-00-345", "reg", "center"),
        ],
        "SHELL": [
            ("SHELL POLSKA Sp. z o.o.", "big", "center"),
            (f"STACJA SHELL NR {rng.randint(100, 899)}", "reg", "center"),
            (f"{street}, {city}", "reg", "center"),
            ("NIP: 526-00-17-932", "reg", "center"),
        ],
        "GREENWAY_EV": [
            ("GREENWAY POLSKA Sp. z o.o.", "big", "center"),
            (f"STACJA ŁADOWANIA GW-{rng.randint(100, 999)}", "reg", "center"),
            (f"{street}, {city}", "reg", "center"),
            ("NIP: 583-32-12-901", "reg", "center"),
        ],
    }[station]

    lines = list(headers)
    lines.append(("-" * 42, "reg", "center"))
    lines.append((f"{dt_str}      W{rng.randint(100000, 999999)}", "reg", "left"))
    if is_invoice:
        lines.append((rng.choice(["FAKTURA VAT NR FV/2026/0412", "FAKTURA UPROSZCZONA"]), "bold", "center"))
        lines.append((f"NIP NABYWCY: {rng.choice(BUYER_NIPS)}", "reg", "left"))
    else:
        lines.append(("PARAGON FISKALNY", "bold", "center"))
    lines.append(("-" * 42, "reg", "center"))

    # Build item blocks (fuels + extras) and shuffle order so fuel can appear at start, middle, or end
    item_blocks = []
    for f in fuels:
        amt_s = fmt_num(f["amount"], f["dec"], use_comma)
        prc_s = fmt_num(f["price"], 2, use_comma)
        tot_s = fmt_num(f["total"], 2, use_comma)
        expr = f"{amt_s}{f['unit']}{sep}{prc_s}"
        if station == "ORLEN" or len(f["name"]) + len(expr) <= 28:
            left_part = f"{f['name']} {expr}"
            pad = max(1, 39 - len(left_part) - len(tot_s))
            item_blocks.append([(f"{left_part}{' ' * pad}{tot_s}A", "reg", "left")])
        else:
            left_part = f"  {expr}"
            pad = max(1, 39 - len(left_part) - len(tot_s))
            item_blocks.append([(f["name"], "reg", "left"), (f"{left_part}{' ' * pad}{tot_s}A", "reg", "left")])

    for ename, eqty, eprc in extra_items:
        etot = round(eqty * eprc, 2)
        e_expr = f"{eqty}*{fmt_num(eprc, 2, use_comma)}"
        etot_s = fmt_num(etot, 2, use_comma)
        e_left = f"{ename} {e_expr}"
        pad = max(1, 39 - len(e_left) - len(etot_s))
        item_blocks.append([(f"{e_left}{' ' * pad}{etot_s}B", "reg", "left")])

    rng.shuffle(item_blocks)
    for blk in item_blocks:
        lines.extend(blk)

    if promo:
        pname, pval = promo
        pval_s = fmt_num(pval, 2, use_comma)
        pad = max(1, 40 - len(pname) - len(pval_s))
        lines.append((f"{pname}{' ' * pad}{pval_s}", "reg", "left"))

    lines.append(("-" * 42, "reg", "center"))
    if is_invoice:
        netto_s = fmt_num(netto, 2, use_comma)
        lines.append((f"RAZEM NETTO:{netto_s:>28}", "reg", "left"))
    lines.append((f"SP.OP.A: {rec_tot_s} PTU 23% {vat_s:>12}", "reg", "left"))
    lines.append((f"Suma PTU:{vat_s:>31}", "reg", "left"))
    lines.append(("=" * 42, "reg", "center"))

    total_label = {
        "ORLEN": "Suma: PLN",
        "BP": "SUMA PLN",
        "CIRCLE_K": "SUMA PLN",
        "MOYA": "DO ZAPŁATY: PLN",
        "SHELL": "RAZEM PLN",
        "GREENWAY_EV": "RAZEM PLN",
    }[station]
    pad_tot = max(1, 30 - len(total_label) - len(rec_tot_s))
    lines.append((f"{total_label}{' ' * pad_tot}{rec_tot_s}", "big", "left"))
    lines.append(("=" * 42, "reg", "center"))

    if rng.random() < 0.5:
        lines.append((f"Karta płatnicza:{rec_tot_s:>24}", "reg", "left"))
    else:
        lines.append((f"Gotówka:{rec_tot_s:>32}", "reg", "left"))
        lines.append((f"Reszta:{fmt_num(0.0, 2, use_comma):>33}", "reg", "left"))

    lines.append((f"KASA {rng.randint(1, 4):02d}  KASJER: {rng.randint(10, 99)}", "reg", "center"))
    lines.append(("DZIĘKUJEMY I ZAPRASZAMY", "reg", "center"))

    raw_text = "\n".join(text for text, _, _ in lines)
    return {
        "station": station,
        "fuels": [
            {
                "name": f["name"],
                "amount": round(f["amount"], 3),
                "unit_price": round(f["price"] * 100),
                "cost": round(f["total"] * 100),
            }
            for f in fuels
        ],
        "receipt_total": round(receipt_total * 100),
        "raw_text": raw_text,
        "lines": lines,
    }


def apply_crumple(img: Image.Image, rng: random.Random) -> Image.Image:
    """Apply subtle sinusoidal paper crumple + shadow folds."""
    arr = np.array(img, dtype=np.float32)
    h, w = arr.shape[:2]
    yy, xx = np.meshgrid(np.arange(h, dtype=np.float32), np.arange(w, dtype=np.float32), indexing="ij")
    amp_x = rng.uniform(1.5, 3.2)
    amp_y = rng.uniform(1.5, 3.5)
    freq_y = rng.uniform(0.012, 0.025)
    phase = rng.uniform(0, 6.28)
    map_x = xx + amp_x * np.sin(yy * freq_y + phase)
    map_y = yy + amp_y * np.cos(xx * 0.015 + phase)
    warped = cv2.remap(arr, map_x, map_y, interpolation=cv2.INTER_LINEAR, borderMode=cv2.BORDER_REPLICATE)

    # Diagonal fold shadow
    fold = 1.0 - 0.14 * np.abs(np.sin((yy * 0.7 + xx * 0.3) * 0.018 + phase))
    warped = np.clip(warped * fold[:, :, None], 0, 255).astype(np.uint8)
    return Image.fromarray(warped)


def render_receipt_image(data: dict, out_path: str, rng: random.Random, noisy: bool = False, crumpled: bool = False) -> None:
    width = 500
    fonts = {
        "reg": get_monospace_font(17),
        "bold": get_monospace_font(18),
        "big": get_monospace_font(23),
    }
    height = 140 + len(data["lines"]) * 26
    paper_base = rng.randint(236, 248)
    bg_color = (paper_base, paper_base - 1, paper_base - 5)
    ink_val = rng.randint(28, 52) if noisy else 35
    ink_color = (ink_val, ink_val, ink_val + 3)

    arr = np.full((height, width, 3), bg_color, dtype=np.uint8)
    noise = np.random.randint(-8, 5, size=(height, width, 1), dtype=np.int16)
    arr = np.clip(arr.astype(np.int16) + noise, 0, 255).astype(np.uint8)
    paper = Image.fromarray(arr, mode="RGB")
    draw = ImageDraw.Draw(paper)

    y_pos = 26
    margin_x = 24
    for text, fkey, align in data["lines"]:
        font = fonts[fkey]
        bbox = draw.textbbox((0, 0), text, font=font)
        tw = bbox[2] - bbox[0]
        th = bbox[3] - bbox[1]
        x_pos = (width - tw) // 2 if align == "center" else margin_x
        draw.text((x_pos, y_pos), text, fill=ink_color, font=font)
        y_pos += th + 7

    y_pos += 10
    bx, bw, bh = 95, width - 190, 48
    cx = bx
    while cx < bx + bw:
        w = rng.choice([2, 3, 5])
        g = rng.choice([2, 3, 4])
        if cx + w < bx + bw:
            draw.rectangle([cx, y_pos, cx + w, y_pos + bh], fill=ink_color)
        cx += w + g

    if crumpled:
        paper = apply_crumple(paper, rng)

    if noisy:
        bg_w, bg_h = width + 80, height + 80
        desk = Image.new("RGB", (bg_w, bg_h), (rng.randint(120, 175), rng.randint(90, 140), rng.randint(60, 105)))
        rotated = paper.rotate(rng.uniform(-2.0, 2.0), expand=True, fillcolor=(140, 110, 80))
        desk.paste(rotated, (max(0, (bg_w - rotated.width) // 2), max(0, (bg_h - rotated.height) // 2)))
        if rng.random() < 0.30:
            desk = desk.filter(ImageFilter.GaussianBlur(radius=0.55))
        paper = desk

    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    paper.save(out_path)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--count", type=int, default=600)
    parser.add_argument("--seed", type=int, default=123)
    args = parser.parse_args()

    base_dir = os.path.dirname(os.path.abspath(__file__))
    rng = random.Random(args.seed)
    out_dir = os.path.join(base_dir, f"dataset_{args.count}_v2")
    img_dir = os.path.join(out_dir, "images")
    os.makedirs(img_dir, exist_ok=True)
    gt_path = os.path.join(out_dir, "ground_truth.jsonl")

    multi_fuel_count = 0
    with open(gt_path, "w", encoding="utf-8") as f:
        for i in range(args.count):
            st = STATIONS[i % len(STATIONS)]
            data = build_receipt_data(st, rng)
            if len(data["fuels"]) > 1:
                multi_fuel_count += 1
            fname = f"receipt_{i:04d}_{st.lower()}.png"
            fpath = os.path.join(img_dir, fname)
            render_receipt_image(data, fpath, rng, noisy=(i % 3 == 0), crumpled=(i % 4 == 0))
            rec = {
                "id": i,
                "station": st,
                "image": f"images/{fname}",
                "fuels": data["fuels"],
                "receipt_total": data["receipt_total"],
                "raw_text": data["raw_text"],
            }
            f.write(json.dumps(rec, ensure_ascii=False) + "\n")
    print(f"Generated {args.count} receipts ({multi_fuel_count} multi-fuel) in {out_dir}")


if __name__ == "__main__":
    main()
