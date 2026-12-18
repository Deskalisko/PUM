import re
from dataclasses import dataclass
from typing import Optional


@dataclass
class ParsedReceipt:
    amount: Optional[float]
    unit_price: Optional[int]  # grosze
    cost: Optional[int]        # grosze
    label: Optional[str] = None


FUEL_HINTS = (
    "95", "98", "e5", "e10", "b7", "pb", "on", "diesel", "ekodiesel", "verva",
    "effecta", "miles", "v-power", "vpower", "ultimate", "eurosuper", "dynamic",
    "lpg", "autogaz", "gaz", "paliwo", "benzyna", "olej nap", "kwh", "energia",
    "adblue", "suprema", "pro", "evo", "fuelsave", "ładowanie", "ladowanie"
)

NON_FUEL_WORDS = (
    "baton", "kawa", "hot dog", "hotdog", "zapiekanka", "woda", "napój", "napoj",
    "płyn", "plyn", "spryskiw", "żarówka", "zarowka", "myjnia", "olej silnikowy",
    "5w30", "5w40", "10w40", "chips", "kanapka", "ciastko"
)

BAD_TOTAL_WORDS = (
    "ptu", "vat", "sp.op", "sp op", "sp . op", "sprzedaż op", "sprzedaz op",
    "podatek", "reszta", "gotówka", "gotowka", "karta", "punkt", "vitay",
    "rabat", "opust", "netto"
)

# Matches:
# 1) 47.71*4.29 204.68
# 2) 46,72 1*5,98 279,39  (OCR read "l" as "1")
# 3) 51,716 6,40 330,98   (OCR dropped "*")
# 4) 23.585*6 64 156 60   (OCR turned "." into space)
PAIR_PATTERN = re.compile(
    r"(\d{1,4}[.,]\d{1,3})\s*(?:l|litr(?:ów|y)?|kwh|1\s*[*x×]|l\s*[*x×]|[*x×])?\s*(\d{1,2}[., ]\d{2,3})(?:\s+(\d{1,4}[., -]\d{2,3}))?",
    re.IGNORECASE,
)

MUL_PATTERN = re.compile(
    r"(\d{1,4}[.,]\d{1,3})\s*(?:l|litr(?:ów|y)?|kwh|szt)?\s*[*x×]\s*(\d{1,2}[., ]\d{2,3})(?:\s+(\d{1,4}[., -]\d{2,3}))?",
    re.IGNORECASE,
)

LITER_PATTERN = re.compile(
    r"(\d{1,3}[.,]\d{1,3})\s*(?:l|litr(?:ów|y)?|kwh)\b",
    re.IGNORECASE,
)

UNIT_PRICE_PATTERN = re.compile(
    r"(\d{1,2}[.,]\d{2,3})\s*(?:zł|pln)?\s*/\s*(?:l|litr|kwh)\b",
    re.IGNORECASE,
)

MONEY_PATTERN = re.compile(r"(\d{1,3}(?:[ ]\d{3})*[., ]\d{2})")
TOTAL_KEYWORD_PATTERN = re.compile(r"\b(do zapłaty|do zaplaty|razem|suma|total|kwota|wartość|wartosc)\b")


def parse_num(raw: str) -> Optional[float]:
    if not raw:
        return None
    s = raw.strip().replace(",", ".")
    # Handle OCR turning decimal separator into "-" or single space (e.g. "6 64" -> "6.64", "125-714" -> "125.71")
    if "-" in s:
        parts = s.split("-")
        if len(parts) == 2 and parts[0].isdigit() and parts[1].isdigit():
            s = f"{parts[0]}.{parts[1][:2]}"
    if " " in s:
        parts = s.split()
        if len(parts) == 2 and len(parts[1]) == 2 and parts[0].isdigit() and parts[1].isdigit():
            s = f"{parts[0]}.{parts[1]}"
        else:
            s = "".join(parts)
    try:
        return float(s)
    except ValueError:
        return None


def extract_label(line: str, prev_line: str, match_start: int) -> Optional[str]:
    prefix = line[:match_start].strip(" :-*")
    if prefix and any(ch.isalpha() for ch in prefix):
        return prefix[:32]
    prev = prev_line.strip(" :-*")
    if prev and any(ch.isalpha() for ch in prev) and not any(b in prev.lower() for b in BAD_TOTAL_WORDS):
        return prev[:32]
    return None


def parse_all_receipts(text: str) -> list[ParsedReceipt]:
    lines = [line.strip() for line in text.splitlines() if line.strip()]

    receipt_total: Optional[float] = None
    for line in lines:
        low = line.lower()
        if any(bad in low for bad in BAD_TOTAL_WORDS):
            continue
        if TOTAL_KEYWORD_PATTERN.search(low):
            matches = MONEY_PATTERN.findall(low)
            if matches:
                receipt_total = parse_num(matches[-1])
                break

    per_line_best = {}
    for i, line in enumerate(lines):
        low = line.lower()
        prev_line = lines[i - 1] if i > 0 else ""
        prev_low = prev_line.lower()
        if any(nf in low for nf in NON_FUEL_WORDS):
            continue
        has_hint = any(h in low or h in prev_low for h in FUEL_HINTS)

        for pat, has_mul in ((MUL_PATTERN, True), (PAIR_PATTERN, False)):
            for m in pat.finditer(low):
                amt = parse_num(m.group(1))
                prc = parse_num(m.group(2))
                line_total = parse_num(m.group(3)) if m.group(3) else None
                if amt is None or prc is None:
                    continue
                if amt > 500.0 and str(int(amt)).startswith(("95", "98")):
                    amt = float(str(amt)[2:])
                if not (0.5 <= amt <= 500.0 and 0.5 <= prc <= 30.0):
                    continue
                if not has_hint and amt == int(amt) and amt <= 10.0:
                    continue
                expected = amt * prc
                if line_total is not None and abs(line_total - expected) > 1.5:
                    continue
                if not has_mul and line_total is None:
                    if receipt_total is None or abs(expected - receipt_total) > 1.5:
                        continue
                score = (1000.0 if has_hint else 0.0) + (200.0 if has_mul else 0.0) + expected
                label = extract_label(line, prev_line, m.start())
                cand = (score, i, amt, prc, line_total or expected, label)
                if i not in per_line_best or score > per_line_best[i][0]:
                    per_line_best[i] = cand

    candidates = sorted(per_line_best.values(), key=lambda x: x[1])
    if candidates:
        # Filter out low-confidence non-fuel lines if at least one high-confidence fuel line exists
        max_score = max(c[0] for c in candidates)
        if max_score >= 1000.0:
            candidates = [c for c in candidates if c[0] >= 1000.0]

        results = []
        single = len(candidates) == 1
        for _, _, amt, prc, line_tot, label in candidates:
            if single and receipt_total is not None and receipt_total <= line_tot + 0.50:
                cost_z = receipt_total
            else:
                cost_z = round(line_tot, 2)
            results.append(
                ParsedReceipt(
                    amount=round(amt, 3),
                    unit_price=round(prc * 100),
                    cost=round(cost_z * 100),
                    label=label,
                )
            )
        return results

    # Fallback single-item regex
    fuel_only_text = "\n".join(
        l for l in lines if not any(nf in l.lower() for nf in NON_FUEL_WORDS)
    ).lower()
    lit = LITER_PATTERN.search(fuel_only_text)
    amount = parse_num(lit.group(1)) if lit else None
    pr = UNIT_PRICE_PATTERN.search(fuel_only_text)
    price_zloty = parse_num(pr.group(1)) if pr else None

    cost_zloty = receipt_total
    if cost_zloty is None:
        all_money = [parse_num(m) for m in MONEY_PATTERN.findall(text.lower())]
        all_money = [m for m in all_money if m is not None]
        if all_money:
            cost_zloty = max(all_money)
    if price_zloty is None and cost_zloty is not None and amount and amount > 0.0:
        price_zloty = cost_zloty / amount

    if amount is None and price_zloty is None and cost_zloty is None:
        return []
    return [
        ParsedReceipt(
            amount=round(amount, 3) if amount is not None else None,
            unit_price=round(price_zloty * 100) if price_zloty is not None else None,
            cost=round(cost_zloty * 100) if cost_zloty is not None else None,
        )
    ]


def parse_receipt(text: str) -> ParsedReceipt:
    items = parse_all_receipts(text)
    return items[0] if items else ParsedReceipt(None, None, None)
