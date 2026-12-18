import os
import random
from datetime import datetime
from PIL import Image, ImageDraw, ImageFont

def get_monospace_font(size):
    font_candidates = [
        "DejaVuSansMono.ttf",
        "LiberationMono-Regular.ttf",
        "consola.ttf",
        "cour.ttf",
        "/System/Library/Fonts/Menlo.ttc",
        "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
    ]
    for font_path in font_candidates:
        try:
            return ImageFont.truetype(font_path, size)
        except IOError:
            continue
    return ImageFont.load_default()

def generuj_paragon(nazwa_pliku="paragon_orlen.png"):
    # Wymuszenie zapisu w dokładnie tym samym katalogu, w którym znajduje się ten plik .py
    katalog_skryptu = os.path.dirname(os.path.abspath(__file__))
    pelna_sciezka = os.path.join(katalog_skryptu, nazwa_pliku)

    width = 480
    height = 980
    bg_color = (246, 245, 240)
    ink_color = (35, 35, 38)
    
    img = Image.new("RGB", (width, height), bg_color)
    draw = ImageDraw.Draw(img)
    
    for _ in range(8000):
        x = random.randint(0, width - 1)
        y = random.randint(0, height - 1)
        shade = random.randint(232, 244)
        img.putpixel((x, y), (shade, shade - 1, shade - 4))

    font_regular = get_monospace_font(17)
    font_bold = get_monospace_font(19)
    font_big = get_monospace_font(24)

    litry = 42.18
    cena_litr = 6.49
    wartosc = round(litry * cena_litr, 2)
    netto = round(wartosc / 1.23, 2)
    vat = round(wartosc - netto, 2)
    teraz = datetime.now().strftime("%Y-%m-%d  %H:%M")

    linie = [
        ("ORLEN S.A.", font_big, "center"),
        ("ul. Chemików 7, 09-411 Płock", font_regular, "center"),
        ("STACJA PALIW NR 1428", font_regular, "center"),
        ("ul. Krakowska 112, 30-001 Kraków", font_regular, "center"),
        ("NIP: 774-00-01-454", font_regular, "center"),
        ("-" * 42, font_regular, "center"),
        (f"{teraz}         NR WYDR. 48192", font_regular, "left"),
        ("PARAGON FISKALNY", font_bold, "center"),
        ("-" * 42, font_regular, "center"),
        ("ON VERVA", font_regular, "left"),
        (f"  {litry:.2f} l x {cena_litr:.2f}          {wartosc:>8.2f} A", font_regular, "left"),
        ("  Dystrybutor: 04", font_regular, "left"),
        ("-" * 42, font_regular, "center"),
        (f"SPRZEDAŻ OPODATKOWANA A:       {wartosc:>8.2f}", font_regular, "left"),
        (f"PTU A 23.00%:                  {vat:>8.2f}", font_regular, "left"),
        (f"SUMA PTU:                      {vat:>8.2f}", font_regular, "left"),
        ("=" * 42, font_regular, "center"),
        (f"SUMA PLN:              {wartosc:>10.2f}", font_big, "left"),
        ("=" * 42, font_regular, "center"),
        ("ROZLICZENIE PŁATNOŚCI:", font_regular, "left"),
        (f"Karta płatnicza:               {wartosc:>8.2f}", font_regular, "left"),
        ("-" * 42, font_regular, "center"),
        ("NR TRANSAKCJI: 00094821", font_regular, "left"),
        ("NR KARTY: ************4812 (VISA)", font_regular, "left"),
        ("KOD AUTORYZACJI: 849201", font_regular, "left"),
        ("AID: A0000000031010", font_regular, "left"),
        ("-" * 42, font_regular, "center"),
        ("NR REJ.: KR 7492A", font_regular, "left"),
        ("PUNKTY VITAY: +210 PKT", font_regular, "left"),
        ("-" * 42, font_regular, "center"),
        ("00142/KASA 02   KASJER: 14", font_regular, "center"),
        ("B7F9A21C94E03D812A7F5541C09E2B1184D302F1", font_regular, "center"),
        ("EAO 1904829104", font_bold, "center"),
        ("DZIĘKUJEMY I ZAPRASZAMY PONOWNIE", font_regular, "center"),
    ]

    y_pos = 30
    margin_x = 24

    for tekst, font, align in linie:
        bbox = draw.textbbox((0, 0), tekst, font=font)
        text_w = bbox[2] - bbox[0]
        text_h = bbox[3] - bbox[1]

        if align == "center":
            x_pos = (width - text_w) // 2
        else:
            x_pos = margin_x

        draw.text((x_pos, y_pos), tekst, fill=ink_color, font=font)
        y_pos += text_h + 7

    y_pos += 10
    barcode_x = 90
    barcode_width = width - 180
    barcode_height = 55
    
    curr_x = barcode_x
    while curr_x < barcode_x + barcode_width:
        bar_w = random.choice([2, 3, 5])
        gap_w = random.choice([2, 3, 4])
        if curr_x + bar_w < barcode_x + barcode_width:
            draw.rectangle([curr_x, y_pos, curr_x + bar_w, y_pos + barcode_height], fill=ink_color)
        curr_x += bar_w + gap_w

    img.save(pelna_sciezka)
    print(f"Zapisano dokładnie tutaj: {pelna_sciezka}")

if __name__ == "__main__":
    generuj_paragon()
