from pathlib import Path
from PIL import Image

def konwertuj_na_eps(folder_wejsciowy, folder_wyjsciowy):
    sciezka_we = Path(folder_wejsciowy)
    sciezka_wy = Path(folder_wyjsciowy)

    sciezka_wy.mkdir(parents=True, exist_ok=True)

    rozszerzenia = (
        '*.png',
        '*.bmp',
        '*.jpg',
        '*.jpeg',
        '*.PNG',
        '*.BMP',
        '*.JPG',
        '*.JPEG',
    )
    pliki = []
    for rozszerzenie in rozszerzenia:
        pliki.extend(sciezka_we.glob(rozszerzenie))

    for plik in pliki:
        try:
            zapis_eps = sciezka_wy / plik.with_suffix('.eps').name
            with Image.open(plik) as obraz:
                # if obraz.mode in ('RGBA', 'P'):
                if obraz.mode != 'RGB':
                    obraz = obraz.convert('RGB')
                obraz.save(zapis_eps, format='EPS')
        except Exception as blad:
            print(f"Błąd podczas konwersji {plik.name}: {blad}")

wejscie = r"C:\Users\Dominik\OneDrive - Uniwersytet Rzeszowski\Uczelniane pliki\STUDIA\5 SEMESTR\Inżynieria Programowania\LABY\Projekt\dokumentacja\figures\diagramy"
wyjscie = wejscie

konwertuj_na_eps(wejscie, wyjscie)