import json
import os
import statistics
import sys
import easyocr

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from test_receipt_parser import parse_receipt


def reconstruct_lines(ocr_items):
    """Same geometric row merging as OcrHelper.reconstructLines on Android."""
    frags = []
    for bbox, text, conf in ocr_items:
        t = text.strip()
        if not t:
            continue
        xs = [p[0] for p in bbox]
        ys = [p[1] for p in bbox]
        left = min(xs)
        cy = (min(ys) + max(ys)) / 2.0
        h = max(1.0, max(ys) - min(ys))
        frags.append((t, left, cy, h))
    if not frags:
        return ""
    median_h = statistics.median([f[3] for f in frags])
    y_tol = max(8.0, median_h * 0.55)
    frags.sort(key=lambda f: f[2])
    rows = []
    centers = []
    for item in frags:
        idx = next((i for i, c in enumerate(centers) if abs(c - item[2]) <= y_tol), -1)
        if idx >= 0:
            rows[idx].append(item)
            centers[idx] = sum(x[2] for x in rows[idx]) / len(rows[idx])
        else:
            rows.append([item])
            centers.append(item[2])
    return "\n".join(" ".join(x[0] for x in sorted(r, key=lambda x: x[1])) for r in rows)


def main():
    base = os.path.dirname(os.path.abspath(__file__))
    gt_path = os.path.join(base, "dataset_600", "ground_truth.jsonl")
    rows = [json.loads(line) for line in open(gt_path, encoding="utf-8")]
    sample = rows[:18]  # 3 per station, includes noisy (i % 3 == 0)

    reader = easyocr.Reader(["pl", "en"], gpu=False, verbose=False)
    ok_amt = 0
    ok_prc = 0
    ok_cost = 0

    for r in sample:
        img_path = os.path.join(base, "dataset_600", r["image"])
        res = reader.readtext(img_path, detail=1)
        text = reconstruct_lines(res)
        got = parse_receipt(text)

        amt_ok = got.amount is not None and abs(got.amount - r["amount"]) < 0.01
        prc_ok = got.unit_price == r["unit_price"]
        cost_ok = got.cost in (r["cost"], r["receipt_total"])
        ok_amt += int(amt_ok)
        ok_prc += int(prc_ok)
        ok_cost += int(cost_ok)

        status = "PASS" if (amt_ok and prc_ok and cost_ok) else "WARN"
        print(f"[{status}] #{r['id']:03d} {r['station']} noisy={r['id']%3==0} | got=({got.amount}, {got.unit_price}, {got.cost}) exp=({r['amount']}, {r['unit_price']}, {r['cost']})")
        if status != "PASS":
            for line in text.splitlines():
                if any(k in line.lower() for k in ("95", "98", "diesel", "verva", "lpg", "kwh", "energia", "suma", "razem", "zap", "*", "x")):
                    print("   OCR:", line)

    n = len(sample)
    print(f"\nEasyOCR summary on {n} PNGs: amount={ok_amt}/{n}, price={ok_prc}/{n}, cost={ok_cost}/{n}")


if __name__ == "__main__":
    main()
