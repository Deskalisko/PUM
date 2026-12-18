# Testy OCR i źródła paragonów testowych (`MotoLog`)

Ten katalog służy do lokalnego testowania i rozwijania parsera paragonów paliwowych (`ReceiptParser.kt`) oraz zbierania wzorcowych paragonów i logów ML Kit z telefonu.

## Narzędzia lokalne
- `test_receipt_parser.py` — lokalny zestaw testów w Pythonie (16 wariantów polskich paragonów paliwowych: ORLEN, BP, Circle K, Shell, Moya, Auchan, Lotos, Amic, GreenWay EV, MOL, Carrefour i przypadki brzegowe).
  Uruchomienie:
  ```powershell
  python ocr_testy\test_receipt_parser.py
  ```
- Podgląd logów OCR na żywo z podłączonego telefonu (w buildzie debugowym):
  ```powershell
  adb logcat -s MotoLogOCR
  ```

---

## Źródła paragonów testowych

### 1. Bazy zdjęć i danych do testów OCR (prawdziwe paragony)
- **ocr_gas_stations (Roboflow Universe)** — zbiór open-source (~20 000 zdjęć paragonów ze stacji benzynowych pod detekcję obiektów i odczyt tekstu):
  - https://universe.roboflow.com/artemkas-workspace-ezfqj/ocr_gas_stations
  - https://universe.roboflow.com/use-cases/meter-reading
- **Receipt OCR Dataset (GenerateRealData)** — paragony ze stacji paliw w formatach PDF, Word, HTML wraz z plikami `.jsonl` zawierającymi prawidłowe odpowiedzi (kwoty, podatki, nazwy pozycji):
  - https://www.generaterealdata.com/blog/receipt-ocr-dataset/
- **Receipt Dataset for Information Extraction (Kaggle)** — baza paragonów detalicznych (w tym paliwowych): zdjęcia JPG + strukturalne pliki JSON z koordynatami tekstu:
  - https://www.kaggle.com/datasets/dhiaznaidi/receiptdatasetssd300v2
- **Receipt-MLLM-OCR (GitHub)** — referencja:
  - https://github.com/billzi2016/Receipt-MLLM-OCR

### 2. Generatory przykładowych paragonów za paliwo (wyłącznie do celów testowych)
- **RapidToolSet (Receipt Generator)** — darmowy generator paragonów termicznych w przeglądarce (ON, PB95, litry, cena za litr, VAT, kod kreskowy):
  - https://rapidtoolset.com/pl/tool/receipt-generator
  - https://rapidtoolset.com/en
- **Fuel Bill Generator (Google Play)** — aplikacja mobilna do generowania wzorów rachunków za tankowanie (PNG/PDF):
  - https://play.google.com/store/apps/details?id=com.fuelbill.generator&hl=pl
  - https://bill-generator.in/tools/fuel-bill-generator
- **Fakturowo.pl** — polski generator pozwalający wystawić przykładowy paragon (np. z numerem rejestracyjnym i 23% VAT) jako PDF:
  - https://www.fakturowo.pl/wystaw/paragon
