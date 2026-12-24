<div align="center">

<p>
  <a href="README.md"><img src="https://img.shields.io/badge/Język-Polski-16A34A?style=for-the-badge" alt="Polski"></a>
  <a href="README.en.md"><img src="https://img.shields.io/badge/Language-English-E5E7EB?style=for-the-badge" alt="English"></a>
</p>

<h1>MotoLog</h1>

<p><strong>Mobilny dziennik tankowań, spalania i kosztów utrzymania pojazdów na Androida — bez konta, bez reklam i z rdzeniem działającym w 100% offline.</strong></p>

<p>
  <a href="https://github.com/Deskalisko/PUM/releases/latest/download/app-release.apk"><img src="https://img.shields.io/badge/Pobierz-APK%20(Android%2012%2B)-BDF56F?style=for-the-badge&logo=android&logoColor=17270B" alt="Pobierz APK"></a>
  <a href="https://github.com/Deskalisko/PUM/releases/latest/download/motolog_demo_flota.csv"><img src="https://img.shields.io/badge/Dane%20testowe-Pobierz%20CSV-F3F4F6?style=for-the-badge" alt="Dane testowe CSV"></a>
  <a href="README/prompt.txt" target="_blank"><img src="https://img.shields.io/badge/Prompty-prompt.txt-F3F4F6?style=for-the-badge" alt="Prompty projektu"></a>
  <a href="README/Zdjecia_diagramy/Dominik%20Kura%C5%9B.pdf" target="_blank"><img src="https://img.shields.io/badge/Szkice%20MD3-PDF-F3F4F6?style=for-the-badge" alt="Szkice MD3 PDF"></a>
  <a href="https://deskalisko.github.io/PUM/privacy-policy.html" target="_blank"><img src="https://img.shields.io/badge/Polityka-Prywatności-F3F4F6?style=for-the-badge" alt="Polityka prywatności"></a>
</p>

</div>

---

## Spis treści

1. [Analiza problemu i przegląd istniejących rozwiązań](#1-analiza-problemu-i-przegląd-istniejących-rozwiązań)
2. [Opis biznesowy projektowanego systemu](#2-opis-biznesowy-projektowanego-systemu)
3. [Modelowanie systemu i jego otoczenia](#3-modelowanie-systemu-i-jego-otoczenia)
4. [Opis techniczny systemu](#4-opis-techniczny-systemu)
5. [Struktura danych i modeli](#5-struktura-danych-i-modeli)
6. [Projekt interfejsu użytkownika (GUI) — etap koncepcyjny](#6-projekt-interfejsu-użytkownika-gui--etap-koncepcyjny)
7. [Implementacja wybranych mechanizmów aplikacji](#7-implementacja-wybranych-mechanizmów-aplikacji)
8. [Prezentacja warstwy użytkowej aplikacji](#8-prezentacja-warstwy-użytkowej-aplikacji)
9. [Testowanie i instrukcja uruchomienia projektu](#9-testowanie-i-instrukcja-uruchomienia-projektu)
10. [Podsumowanie](#10-podsumowanie)
11. [Prompty projektu i prywatność](#11-prompty-projektu-i-prywatność)

---

## 1. Analiza problemu i przegląd istniejących rozwiązań

Na koszty utrzymania samochodu składają się regularne tankowania lub ładowania, a także serwis, ubezpieczenia, przeglądy i raty leasingowe. Wielu kierowców zapisuje te koszty na papierowych paragonach, w luźnych notatkach albo próbuje je po prostu zapamiętać. Takie rozproszenie utrudnia policzenie realnych wydatków na auto i wyłapanie nagłego wzrostu spalania, który często sygnalizuje usterkę. Problem rośnie, gdy w domu jest kilka pojazdów, a o kończącej się polisie OC czy badaniu technicznym łatwo zapomnieć.

### 1.1. Uzasadnienie potrzeby opracowania rozwiązania

Dostępne na rynku aplikacje do kontroli wydatków na auto nie zawsze sprawdzają się w codziennym użyciu. Wiele z nich wymaga założenia konta i stałego dostępu do internetu, co utrudnia szybki zapis danych na stacji paliw ze słabym zasięgiem albo w garażu podziemnym. Część darmowych narzędzi blokuje podgląd szczegółowych statystyk, skanowanie paragonów czy tworzenie kopii zapasowych za płatną subskrypcją lub zasypuje ekran reklamami.

Aplikacja **MotoLog** rozwiązuje te problemy, przenosząc zapis i przetwarzanie danych bezpośrednio na telefon użytkownika. Dzięki temu system działa szybko, bez konieczności rejestracji i niezależnie od połączenia z siecią, a przenoszenie historii między urządzeniami zapewnia darmowy eksport do pliku.

#### Główne cele systemu

Głównym celem jest uproszczenie zapisu tankowań i ładowań przez odczyt paragonów (OCR) oraz automatyczne wyliczanie średniego zużycia paliwa lub energii i zasięgu auta. Aplikacja porządkuje też wydatki w kategoriach, przechowuje historię wpisów i prognozuje miesięczny budżet. System obsługuje kilka pojazdów o różnych napędach (w tym auta dwupaliwowe i hybrydowe), pozwala eksportować i importować dane z pliku oraz wysyła lokalne powiadomienia o zbliżających się opłatach i przeglądach.

Szczegółową analizę problemów biznesowych, zakres projektu oraz pełną listę wymagań i reguł działania systemu opisano w sekcji [2. Opis biznesowy projektowanego systemu](#2-opis-biznesowy-projektowanego-systemu).

### 1.2. Przegląd istniejących rozwiązań

Przeanalizowano cztery istniejące narzędzia wspierające kierowców w kontroli spalania i kosztów eksploatacji pojazdu: kalkulator przeglądarkowy **[spalanie.formuly.pl](https://spalanie.formuly.pl)**, aplikacje mobilne **Drivvo** oraz **Yanosik**, a także platformę webowo-mobilną **Spritmonitor**.

#### Rozwiązanie 1: spalanie.formuly.pl

Serwis **[spalanie.formuly.pl](https://spalanie.formuly.pl)** to darmowy kalkulator internetowy dostępny wyłącznie przez przeglądarkę WWW, bez aplikacji mobilnych i rejestracji konta. Udostępnia dwa proste formularze działające bezstanowo: kalkulator średniego spalania wraz z kosztem przejechania 100 km oraz kalkulator kosztu planowanej trasy, uzupełnione o wzory obliczeniowe i porady.

- **Zalety:** natychmiastowe działanie bez logowania, czytelne przeliczanie wyniku w czasie rzeczywistym, brak przekazywania danych osobowych.
- **Ograniczenia:** brak zapisu historii i profili pojazdów, brak ewidencji kosztów pozapaliwowych, wykresów oraz przypomnień, konieczność stałego dostępu do internetu.

<div align="center">
<table>
  <tr>
    <th align="center">Kalkulator średniego spalania</th>
    <th align="center">Kalkulator kosztu trasy</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/formula_5.png" alt="Kalkulator średniego spalania" width="380"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/formula_4.png" alt="Kalkulator kosztu trasy" width="380"></td>
  </tr>
</table>
<p><em>Widoki kalkulatorów w serwisie spalanie.formuly.pl: zużycie na 100 km i koszt przejazdu (opracowanie własne na podstawie zrzutów ekranu z serwisu WWW).</em></p>
</div>

#### Rozwiązanie 2: Drivvo

**Drivvo** to rozbudowany dziennik eksploatacji pojazdu na systemy Android, iOS oraz WWW. Wymaga założenia konta użytkownika i synchronizacji danych w chmurze. Pozwala rejestrować tankowania ze spalaniem, prowadzić wiele pojazdów, kategoryzować wydatki oraz konfigurować przypomnienia czasowe i przebiegowe.

- **Zalety:** bogaty katalog kategorii wydatków i szablonów przypomnień, oś czasu zdarzeń, czytelne podsumowania kosztów oraz obsługa wielu pojazdów.
- **Ograniczenia:** wymóg rejestracji konta, ukrywanie części statystyk na ekranie głównym oraz wymaganie płatnej subskrypcji PRO do usunięcia reklam, wykonywania kopii zapasowych oraz eksportu danych (CSV/Excel).

<div align="center">
<table>
  <tr>
    <th align="center">Ekran główny</th>
    <th align="center">Szybkie dodawanie wpisów</th>
    <th align="center">Szablony przypomnień</th>
    <th align="center">Zakres płatnego planu PRO</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_8.jpg" alt="Drivvo ekran główny" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_9.jpg" alt="Drivvo szybkie dodawanie" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_10.jpg" alt="Drivvo przypomnienia" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_12.jpg" alt="Drivvo PRO" width="200"></td>
  </tr>
</table>
<p><em>Kluczowe widoki aplikacji Drivvo: oś czasu z blokadą podsumowania, wybór zdarzenia, przypomnienia, funkcje płatne (opracowanie własne na podstawie zrzutów ekranu z aplikacji Drivvo).</em></p>
</div>

#### Rozwiązanie 3: Yanosik

**Yanosik** to polska aplikacja mobilna (Android, iOS) łącząca nawigację i ostrzeganie drogowe z modułem Garaż. Po utworzeniu konta umożliwia dodanie pojazdów po numerze rejestracyjnym, przechowywanie wzorów dokumentów, ustawianie przypomnień o polisie OC i przeglądzie oraz zapisywanie wydatków w podstawowych kategoriach.

- **Zalety:** darmowy dostęp do modułu pojazdu, szybkie przyciski wyboru daty (Dzisiaj, Wczoraj), przejrzysty podział kosztów na kategorie i wzory dokumentów w Teczce.
- **Ograniczenia:** brak pola przebiegu w formularzu paliwa i brak obliczania spalania, odsyłanie do zewnętrznej aplikacji PanParagon w celu skanowania paragonów, pełnoekranowe reklamy oraz wymóg konta i stałego dostępu do sieci.

<div align="center">
<table>
  <tr>
    <th align="center">Ekran modułu Garaż i usług</th>
    <th align="center">Formularz tankowania</th>
    <th align="center">Wykres wydatków i OCR</th>
    <th align="center">Podsumowanie kosztów</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_6.jpg" alt="Yanosik Garaż" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_13.jpg" alt="Yanosik tankowanie" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_14.jpg" alt="Yanosik OCR" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_16.jpg" alt="Yanosik koszty" width="200"></td>
  </tr>
</table>
<p><em>Wybrane widoki aplikacji Yanosik: garaż, dodawanie paliwa, baner PanParagon, zestawienie wydatków (opracowanie własne na podstawie zrzutów ekranu z aplikacji Yanosik).</em></p>
</div>

#### Rozwiązanie 4: Spritmonitor

**Spritmonitor** to europejska platforma (portal WWW oraz aplikacje Android i iOS) do szczegółowej ewidencji zużycia paliwa, energii elektrycznej i kosztów eksploatacji. Pozwala korzystać z aplikacji lokalnie bez konta lub synchronizować wpisy z portalem, rozróżnia tankowania pełne i częściowe, obsługuje wiele pojazdów i udostępnia darmowy eksport danych do plików CSV.

- **Zalety:** praca bez wymogu rejestracji, wysoka dokładność obliczeń spalania (w tym kWh/100 km), darmowy eksport do CSV, przypomnienia według daty i przebiegu oraz porównywanie wyników z bazą modeli.
- **Ograniczenia:** przestarzały, przeładowany formularzami interfejs, błędy domyślnych walut (EUR lub ARS mimo polskiego języka), domyślne upublicznianie wpisów przy założeniu konta oraz reklamy w wersji darmowej.

<div align="center">
<table>
  <tr>
    <th align="center">Ekran logowania</th>
    <th align="center">Formularz tankowania</th>
    <th align="center">Przypomnienia</th>
    <th align="center">Darmowy eksport danych</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_1.jpg" alt="Spritmonitor start" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_7.jpg" alt="Spritmonitor tankowanie" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_18.jpg" alt="Spritmonitor przypomnienia" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_33.jpg" alt="Spritmonitor CSV" width="200"></td>
  </tr>
</table>
<p><em>Kluczowe widoki systemu Spritmonitor: start bez konta, formularz wpisu, alerty serwisowe, eksport CSV (opracowanie własne na podstawie zrzutów ekranu z aplikacji Spritmonitor).</em></p>
</div>

#### Porównanie analizowanych systemów

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Kryterium</th>
      <th align="center"><a href="https://spalanie.formuly.pl">spalanie.formuly.pl</a></th>
      <th align="center">Drivvo</th>
      <th align="center">Yanosik</th>
      <th align="center">Spritmonitor</th>
      <th align="center"><strong>MotoLog</strong></th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Platformy</strong></td>
      <td>Przeglądarka WWW</td>
      <td>Android, iOS, WWW</td>
      <td>Android, iOS</td>
      <td>Android, iOS, WWW</td>
      <td><strong>Android 12+</strong><br>(smartfony i tablety)</td>
    </tr>
    <tr>
      <td><strong>Główne funkcje</strong></td>
      <td>Kalkulator spalania i kosztu trasy, wzory obliczeniowe</td>
      <td>Dziennik tankowań, kosztów, serwisu, tras i przychodów, wykresy</td>
      <td>Nawigacja, ostrzeganie drogowe, ewidencja wydatków, Teczka dokumentów</td>
      <td>Ewidencja spalania (l i kWh) oraz kosztów, porównanie z bazą modeli</td>
      <td>Dziennik tankowań (l i kWh) i wydatków, <strong>dwufazowy kalkulator zasięgu</strong>, planer trasy, prognoza budżetu</td>
    </tr>
    <tr>
      <td><strong>Konto i praca offline</strong></td>
      <td>Brak konta, wymaga sieci</td>
      <td>Konto i chmura producenta</td>
      <td>Konto dla usług auta, wymaga sieci</td>
      <td>Opcjonalne konto, możliwy tryb lokalny</td>
      <td>Brak konta, <strong>lokalna baza offline</strong><br>(opcjonalne zgłoszenia błędów online)</td>
    </tr>
    <tr>
      <td><strong>Wiele pojazdów</strong></td>
      <td>Brak zapisu pojazdów</td>
      <td>Tak (limit w wersji darmowej)</td>
      <td>Tak (w koncie kierowcy)</td>
      <td>Tak (osobne profile i statystyki)</td>
      <td>Tak (nielimitowane profile, zdjęcia 1:1, 1–2 źródła zasilania)</td>
    </tr>
    <tr>
      <td><strong>Skanowanie OCR</strong></td>
      <td>Brak</td>
      <td>W planie płatnym</td>
      <td>Brak (odesłanie do PanParagon)</td>
      <td>Tylko załączniki zdjęć</td>
      <td><strong>Wbudowany offline (ML Kit v2)</strong>,<br>obsługa wielu paliw i korekta pól</td>
    </tr>
    <tr>
      <td><strong>Przypomnienia</strong></td>
      <td>Brak</td>
      <td>Według daty i przebiegu</td>
      <td>Polisa OC i badanie techniczne</td>
      <td>Według daty i przebiegu</td>
      <td><strong>Hybrydowe:</strong> data z godziną, cykliczność i próg przebiegu (&lt;= 1 000 km)</td>
    </tr>
    <tr>
      <td><strong>Interfejs (UX)</strong></td>
      <td>Prosty formularz WWW</td>
      <td>Nowoczesny, lecz przeładowany ekran</td>
      <td>Rozbudowany asystent z banerami</td>
      <td>Przestarzały, techniczny układ formularzy</td>
      <td><strong>Natywny Material Design 3</strong> (jasny / ciemny / systemowy), PL/EN, tryb dostępności, układ tabletowy</td>
    </tr>
    <tr>
      <td><strong>Model płatności</strong></td>
      <td>Darmowy</td>
      <td>Freemium (plan PRO odblokowuje statystyki i eksport)</td>
      <td>Darmowy z reklamami</td>
      <td>Darmowy z reklamami (płatne ich usunięcie)</td>
      <td><strong>Darmowy</strong>, bez reklam i subskrypcji</td>
    </tr>
    <tr>
      <td><strong>Eksport i kopia danych</strong></td>
      <td>Brak</td>
      <td>Eksport CSV/Excel i kopia w planie PRO</td>
      <td>Brak</td>
      <td>Darmowy eksport do CSV</td>
      <td><strong>Darmowy eksport i atomowy import CSV</strong> (41 kolumn)</td>
    </tr>
  </tbody>
</table>
</div>

### 1.3. Wyróżniki systemu MotoLog

Na tle przeanalizowanych rozwiązań system MotoLog wyróżnia się następującymi cechami:

- **Prywatność i darmowy eksport danych.** Historia pojazdów zapisuje się lokalnie na urządzeniu, bez konta i logowania. Dane można wyeksportować i przywrócić w bezstratnym pliku CSV (41 kolumn), a w razie potrzeby usunąć w całości po potwierdzeniu biometrią lub PIN-em telefonu.
- **Nowoczesny interfejs Material Design 3.** Aplikacja działa w trybie jasnym, ciemnym albo systemowym, wspiera język polski i angielski, skalowanie interfejsu (88%, 100%, 115%) oraz tryb dostępności. Na tabletach automatycznie przełącza się na boczny pasek nawigacji i układ dwukolumnowy (Master–Detail).
- **Wbudowany lokalny moduł OCR.** Odczyt ilości, ceny, kosztu i rodzaju paliwa z paragonu działa offline na urządzeniu. Przy autach dwupaliwowych użytkownik wybiera właściwe źródło z odczytanej listy, a każde pole można poprawić przed zapisem.
- **Automatyczna walidacja spójności wpisów.** Formularz na bieżąco przelicza trzecią wartość z dowolnych dwóch (`ilość`, `cena`, `koszt`), pilnuje chronologii przebiegu i ostrzega przed wpisem z datą wsteczną.
- **Obsługa wielu napędów i hybrydowe przypomnienia.** Jeden dziennik obejmuje auta spalinowe, LPG, hybrydy PHEV i elektryczne (l/100 km i kWh/100 km), dwufazowy kalkulator zasięgu, planer trasy oraz prognozę budżetu. Powiadomienia działają według daty z dokładną godziną (z własną cyklicznością) albo według przebiegu (`<= 1 000 km` do kolejnego serwisu).

---

## 2. Opis biznesowy projektowanego systemu

System to aplikacja mobilna dla kierowców i właścicieli jednego lub kilku pojazdów — spalinowych, hybrydowych i elektrycznych. Użytkownik zapisuje w niej zdarzenia od razu na stacji paliw, przy ładowarce albo po wizycie w warsztacie.

### 2.1. Opis stanu obecnego

Obecnie kierowcy najczęściej śledzą wydatki na samochód ręcznie, w rozproszony sposób:

1. Kierowca tankuje pojazd lub opłaca koszty eksploatacyjne (ubezpieczenie, serwis, rata leasingu).
2. Informacje o wydatkach i przebiegu kierowca próbuje zapamiętać albo zapisuje w luźnych notatkach i na paragonach.
3. Obliczenie średniego spalania wymaga ręcznych przeliczeń kalkulatorem na podstawie zapisanego przebiegu i ilości paliwa.
4. Kierowca samodzielnie pilnuje terminów badań technicznych, polis OC/AC oraz rat leasingowych bez automatycznych przypomnień.
5. Przy kilku pojazdach brakuje jednego miejsca, w którym można porównać koszty ich utrzymania.

W efekcie łatwo stracić kontrolę nad wydatkami na auto, trudno o dokładne dane o spalaniu, a o ważnych przeglądach czy polisach OC przypomina się często w ostatniej chwili.

### 2.2. Identyfikacja problemów biznesowych

Na podstawie analizy stanu obecnego zidentyfikowano kluczowe problemy biznesowe zestawione poniżej:

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Zidentyfikowany problem</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>P-01</strong></td>
      <td>Brak możliwości szybkiego i bieżącego wyliczania realnego zużycia paliwa/energii bezpośrednio po tankowaniu.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-02</strong></td>
      <td>Trudność w oszacowaniu miesięcznych kosztów utrzymania pojazdu z powodu rozproszonych danych o wydatkach.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-03</strong></td>
      <td>Ryzyko przeoczenia ważnych terminów opłat, ubezpieczeń OC/AC oraz okresowych przeglądów technicznych.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-04</strong></td>
      <td>Brak możliwości wygodnego zarządzania danymi eksploatacyjnymi dla więcej niż jednego pojazdu w jednym miejscu.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-05</strong></td>
      <td>Utrata możliwości rejestracji danych w przypadku braku połączenia z siecią internetową w trasie.</td>
    </tr>
  </tbody>
</table>
</div>

### 2.3. Opis stanu docelowego

Po wdrożeniu aplikacji prowadzenie ewidencji pojazdu przebiega następująco:

1. Użytkownik uruchamia aplikację na smartfonie bezpośrednio po tankowaniu lub poniesieniu wydatku eksploatacyjnego.
2. System zapisuje wpis w bazie danych na urządzeniu i działa w pełni bez dostępu do internetu.
3. Aplikacja automatycznie przelicza średnie spalanie (l/100 km lub kWh/100 km) oraz szacuje dostępny zasięg pojazdu.
4. System generuje przejrzyste statystyki wydatków oraz prognozuje budżet na kolejny miesiąc w oparciu o dane historyczne.
5. Aplikacja wysyła powiadomienie przypominające o zbliżającym się terminie przeglądu technicznego, płatności polisy lub osiągnięciu przebiegu kolejnego serwisu.
6. Użytkownik wygodnie przełącza się pomiędzy profilami swoich pojazdów w jednej aplikacji.
7. Użytkownik w dowolnym momencie wykonuje darmowy eksport oraz przywracanie historii pojazdu z pliku CSV w celu zabezpieczenia danych lub przeniesienia ich na inne urządzenie.

### 2.4. Identyfikacja interesariuszy

W ramach projektowanego systemu zidentyfikowano następujące grupy interesariuszy oraz ich role:

- **Użytkownik** — osoba bezpośrednio korzystająca z aplikacji. Wprowadza dane o tankowaniach i kosztach, analizuje statystyki zużycia paliwa/energii oraz odbiera przypomnienia o terminach opłat i przeglądów.
- **Autor / Deweloper systemu** — odpowiada za stworzenie i rozwój aplikacji. Zależy mu na jej stabilnym działaniu, poprawianiu błędów na podstawie opinii użytkowników oraz dodawaniu nowych funkcji.
- **Współwłaściciele i domownicy (interesariusze pośredni)** — osoby niekorzystające bezpośrednio z aplikacji, ale zainteresowane kontrolą wspólnych wydatków na auta oraz terminowością polis i przeglądów.

### 2.5. Określenie zakresu projektowanego systemu

#### Funkcjonalności objęte zakresem projektu

- tworzenie, edycja oraz usuwanie profili pojazdów (marka, model, numer rejestracyjny, rocznik, przebieg, zdjęcie z pamięci urządzenia z kadrowaniem 1:1, do dwóch niezależnych źródeł zasilania wraz z pojemnością zbiornika lub baterii),
- rejestrowanie tankowań (stan licznika, ilość paliwa lub energii, koszt łączny, opcja oznaczenia pominiętego tankowania) na jednej wspólnej liście historii wraz z oddzielnym obliczaniem średniego spalania dla każdego źródła zasilania,
- rozpoznawanie tekstu (OCR) z fotografii paragonu (w tym wielu pozycji paliwowych na jednym paragonie) z możliwością weryfikacji i ręcznej korekty odczytanych pól,
- dwufazowy kalkulator zasięgu pojazdu na podstawie stanu paliwa/energii i wyliczonego średniego zużycia (PHEV, LPG+benzyna, jedno źródło),
- ewidencja kosztów dodatkowych z podziałem na kategorie (naprawy, polisy OC/AC, raty leasingowe z cyklicznością, badania techniczne, inne),
- planowanie oraz automatyczne generowanie lokalnych powiadomień systemowych o nadchodzących terminach opłat, przeglądów i przebiegu kolejnego serwisu (`<= 1 000 km`, w tym dla zobowiązań cyklicznych),
- generowanie prognozy wydatków na kolejny miesiąc na podstawie agregacji danych historycznych,
- działanie rdzenia w trybie offline z lokalnym przechowywaniem danych na urządzeniu oraz opcjonalnym formularzem _Zgłoś problem_ wysyłającym zgłoszenie ze zrzutami ekranu przez Cloudflare Worker,
- przełączanie widoku pomiędzy zdefiniowanymi pojazdami, tryby motywu Material Design 3 (Systemowy / Jasny / Ciemny), adaptacyjny układ tabletowy, język PL/EN, skalowanie interfejsu oraz tryb Dostępności,
- 12-krokowy interaktywny instruktaż wprowadzający oraz ekran pustego garażu dla nowych użytkowników,
- eksport oraz przywracanie historii wpisów pojazdu z pliku CSV (41 kolumn) oraz czyszczenie całej bazy danych po potwierdzeniu biometrią lub blokadą urządzenia.

#### Funkcjonalności poza zakresem projektu

- **Bezpośrednia komunikacja ze sprzętem pojazdu:** System nie odczytuje parametrów samochodu w czasie rzeczywistym poprzez interfejsy diagnostyczne (np. adaptery OBD-II lub Bluetooth).
- **Automatyczne pobieranie danych zewnętrznych:** Aplikacja nie pobiera z zewnętrznych serwisów internetowych cen paliw ani kursów walut.
- **Zaawansowane usługi geolokalizacyjne:** Aplikacja nie zawiera modułu nawigacji satelitarnej z wyznaczaniem trasy i prowadzeniem krok po kroku.
- **Synchronizacja w chmurze i wsparcie dla iOS:** Aplikacja nie synchronizuje bazy na zewnętrznych serwerach ani nie posiada wersji na system iOS.

### 2.6. Wymagania systemowe

#### Wymagania funkcjonalne

Specyfikacja wymagań funkcjonalnych określa funkcje systemu opracowane na podstawie analizy procesów i problemów biznesowych (`WF-01`–`WF-17`).

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Wymaganie funkcjonalne</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>WF-01</strong></td>
      <td>System musi umożliwiać użytkownikowi dodanie i edycję profilu pojazdu ze wskazaniem marki (min. 2 znaki), modelu, unikalnego numeru rejestracyjnego (min. 3 znaki), rocznika (<code>1900</code>–rok bieżący + 1), początkowego stanu licznika, jednego lub dwóch różnych źródeł zasilania (Benzyna, Diesel, LPG, Prąd — z zachowaną zgodnością z 95/98 w bazie), pojemności każdego zbiornika lub baterii (<code>1–300</code> l/kWh) oraz zdjęcia z pamięci urządzenia z kadrowaniem 1:1.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-02</strong></td>
      <td>System musi umożliwiać rejestrowanie wpisu tankowania lub ładowania zawierającego datę, wybór źródła zasilania, stan licznika, ilość paliwa/energii, cenę jednostkową (za litr lub kWh), łączny koszt oraz opcję oznaczenia pominiętego wcześniejszego tankowania, zapewniając automatyczne przeliczanie trzeciej wartości na podstawie dwóch wpisanych.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-03</strong></td>
      <td>System musi automatycznie obliczać średnie zużycie paliwa lub energii na 100 km pomiędzy pełnymi tankowaniami, oddzielnie dla każdego zdefiniowanego źródła zasilania w pojeździe, z wyjątkiem wpisów oznaczonych jako poprzedzone pominięciem tankowania.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-04</strong></td>
      <td>System musi umożliwiać wyliczanie przewidywanego zasięgu pojazdu (dwufazowo dla PHEV i LPG+benzyna oraz w oparciu o okna Ostatnie / Ostatnie 3 / Wszystko) oraz zapotrzebowania na paliwo/energię lub zasięgu z budżetu dla planowanej trasy.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-05</strong></td>
      <td>System musi umożliwiać rejestrowanie wydatków eksploatacyjnych z podziałem na kategorie (naprawa, ubezpieczenie, leasing, przegląd, inne) wraz z własną cyklicznością (tygodnie / miesiące / lata i opcjonalna data końca).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-06</strong></td>
      <td>System musi umożliwiać planowanie, edycję i generowanie lokalnych powiadomień o terminach opłat, przeglądów oraz osiągnięciu przebiegu kolejnego serwisu (próg <code>&lt;= 1 000 km</code> liczony dla najnowszego wpisu w każdej kategorii serwisu; na ekranie Start również okno <code>30 dni</code>), w tym automatyczne tworzenie domyślnego przypomnienia (7 dni przed terminem o 09:00, z możliwością zmiany dni oraz godziny i minut w Ustawieniach) i definiowanie wielu własnych przypomnień dla jednego zdarzenia.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-07</strong></td>
      <td>System musi generować prognozę wydatków na nadchodzący miesiąc na podstawie średnich kosztów paliwa z wybranego zakresu (z pominięciem niepełnego bieżącego miesiąca, gdy dostępne są wcześniejsze miesiące) oraz zaplanowanych i cyklicznych zobowiązań eksploatacyjnych.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-08</strong></td>
      <td>System musi umożliwiać przełączanie aktywnego widoku między wieloma zdefiniowanymi pojazdami.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-09</strong></td>
      <td>System musi umożliwiać przeglądanie, filtrowanie, edycję i usuwanie historii wszystkich wpisów dla wybranego pojazdu (usuwanie dostępne z ekranu edycji po potwierdzeniu).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-10</strong></td>
      <td>System musi wykonywać wszystkie operacje zapisu i odczytu danych w lokalnej bazie na urządzeniu bez wymogu połączenia z siecią internetową.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-11</strong></td>
      <td>System musi umożliwiać skanowanie paragonu za pomocą aparatu urządzenia i automatyczne odczytywanie danych tankowania (OCR, w tym wykrywanie wielu paliw z wyborem przez użytkownika) z możliwością wielokrotnego powtórzenia zdjęcia oraz ręcznej edycji dowolnego pola przed zapisem.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-12</strong></td>
      <td>System musi umożliwiać eksport historii wpisów do pliku CSV (dla wybranych pojazdów lub całej bazy, 41 kolumn) oraz atomowe przywracanie danych z pliku CSV (scalenie lub zastąpienie z podglądem).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-13</strong></td>
      <td>System musi prowadzić nowego użytkownika przez ekran pustego garażu oraz 12-krokowy interaktywny instruktaż (<em>spotlight</em>) pokazujący główne funkcje aplikacji, z możliwością ponownego uruchomienia instruktażu z Ustawień.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-14</strong></td>
      <td>System musi umożliwiać personalizację interfejsu w Ustawieniach: wybór języka (PL/EN), motywu Material Design 3 (Systemowy / Jasny / Ciemny), skali interfejsu (88%, 100%, 115%) oraz trybu Dostępności.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-15</strong></td>
      <td>System musi automatycznie dostosowywać układ ekranów do smartfonów (minimalna szerokość <code>320 dp</code>) i tabletów (boczny pasek nawigacji oraz widok dwukolumnowy Master–Detail).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-16</strong></td>
      <td>System musi umożliwiać wyczyszczenie wszystkich danych z lokalnej bazy po potwierdzeniu w oknie dialogowym oraz — jeśli na urządzeniu skonfigurowano biometrię lub blokadę ekranu — dodatkowej autoryzacji (<code>BiometricPrompt</code>).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-17</strong></td>
      <td>System musi udostępniać opcjonalny formularz ręcznego zgłaszania błędów z możliwością dołączenia do 2 zrzutów ekranu i wysyłką przez Cloudflare Worker.</td>
    </tr>
  </tbody>
</table>
</div>

#### Powiązanie wymagań funkcjonalnych z problemami biznesowymi

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Problem biznesowy</th>
      <th align="left">Powiązane wymagania funkcjonalne</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>P-01</strong> — Brak bieżącego wyliczania spalania</td>
      <td>WF-02, WF-03, WF-04, WF-11</td>
    </tr>
    <tr>
      <td><strong>P-02</strong> — Trudność w oszacowaniu kosztów</td>
      <td>WF-05, WF-07, WF-09, WF-12</td>
    </tr>
    <tr>
      <td><strong>P-03</strong> — Ryzyko przeoczenia terminów</td>
      <td>WF-06</td>
    </tr>
    <tr>
      <td><strong>P-04</strong> — Brak obsługi wielu pojazdów</td>
      <td>WF-01, WF-08, WF-12, WF-15</td>
    </tr>
    <tr>
      <td><strong>P-05</strong> — Utrata możliwości rejestracji danych w trybie offline</td>
      <td>WF-10</td>
    </tr>
  </tbody>
</table>
</div>

_Wymagania przekrojowe `WF-13`, `WF-14`, `WF-16` i `WF-17` wspierają wdrożenie użytkownika, ergonomię, bezpieczeństwo lokalnych danych oraz rozwój aplikacji i nie wprowadzają odrębnych problemów biznesowych poza `P-01`–`P-05`._

#### Wymagania niefunkcjonalne

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="center">Kategoria</th>
      <th align="left">Wymaganie niefunkcjonalne</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>WNF-01</strong></td>
      <td align="center">Wydajność</td>
      <td>Przy lokalnej bazie 1000 wpisów wyliczenie spalania i odświeżenie wykresu musi trwać poniżej 0,8 s, a lokalne przetworzenie zdjęcia paragonu przez moduł OCR oraz eksport danych do pliku CSV — poniżej 3 s.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-02</strong></td>
      <td align="center">Użyteczność</td>
      <td>Interfejs musi być spójny ze standardem Material Design 3 (motywy Systemowy / Jasny / Ciemny, responsywny układ na smartfony i tablety, tryb Dostępności, język PL/EN). Formularz tankowania pozwala na szybki zapis wpisu po uzupełnieniu licznika, ilości i kosztu.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-03</strong></td>
      <td align="center">Niezawodność</td>
      <td>Rdzeń systemu realizuje pełny zapis, odczyt oraz analitykę w 100% lokalnie na urządzeniu, bez połączenia z siecią Internet, z atomowym importem CSV w transakcji bazy danych.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-04</strong></td>
      <td align="center">Kompatybilność</td>
      <td>Aplikacja działa na systemie Android od wersji 12.0 (API 31) na ekranach o minimalnej szerokości <code>320 dp</code> (<code>requiresSmallestWidthDp="320"</code>), wymaga wolnej pamięci urządzenia na bazę danych, zdjęcia oraz pliki CSV, a do modułu OCR — aparatu o rozdzielczości min. 8 Mpx z autofokusem.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-05</strong></td>
      <td align="center">Dostępność</td>
      <td>Wszystkie funkcje aplikacji (w tym moduł OCR, pełne statystyki oraz eksport do CSV) są dostępne bez konieczności zakładania konta, wyświetlania reklam oraz opłat subskrypcyjnych.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-06</strong></td>
      <td align="center">Bezpieczeństwo i prywatność</td>
      <td>Automatyczna kopia zapasowa systemu Android jest wyłączona (<code>allowBackup="false"</code>), aplikacja korzysta z minimalnego zestawu uprawnień (<code>INTERNET</code>, <code>POST_NOTIFICATIONS</code>, <code>RECEIVE_BOOT_COMPLETED</code> oraz <code>USE_BIOMETRIC</code> z biblioteki <code>androidx.biometric</code>), a usunięcie całej bazy wymaga potwierdzenia oraz autoryzacji biometrią lub blokadą urządzenia (jeśli jest skonfigurowana).</td>
    </tr>
  </tbody>
</table>
</div>

### 2.7. Reguły biznesowe

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Reguła biznesowa</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>RB-01</strong></td>
      <td>Wartość przebiegu w nowym wpisie tankowania dla danego pojazdu musi być większa niż przebieg w poprzednim wpisie, a podczas edycji wpisu w środku historii musi dodatkowo pozostać mniejsza niż przebieg w kolejnym wpisie.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-02</strong></td>
      <td>Obliczenie średniego spalania wykonuje się wyłącznie pomiędzy tankowaniami oznaczonymi jako tankowanie do pełna, oddzielnie dla każdego zdefiniowanego źródła zasilania w pojeździe, z wyjątkiem sytuacji oznaczenia wpisu jako poprzedzonego pominięciem ostatniego tankowania.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-03</strong></td>
      <td>Dla każdego zdefiniowanego terminu wydatku eksploatacyjnego (np. polisy, badania technicznego, serwisu lub raty) system domyślnie generuje automatyczne przypomnienie przed datą zdarzenia (domyślnie 7 dni o 09:00, konfigurowalne w Ustawieniach), umożliwiając użytkownikowi modyfikację terminu z godziną i minutami, dodanie kolejnych powiadomień oraz obsługę alertu przebiegowego (<code>&lt;= 1 000 km</code> dla najnowszego wpisu w danej kategorii serwisu).</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-04</strong></td>
      <td>Wartości łącznego kosztu, ilości paliwa (l) lub energii (kWh) oraz ceny jednostkowej muszą być dodatnie i wzajemnie spójne arytmetycznie (<code>koszt = ilość × cena jednostkowa</code> z tolerancją zaokrąglenia 1 grosza). Wprowadzenie dwóch z tych wartości powoduje automatyczne przeliczenie trzeciej, a większa rozbieżność blokuje zapis i wyświetla komunikat błędu.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-05</strong></td>
      <td>Data nowego wpisu tankowania nie powinna być wcześniejsza niż data ostatniego zarejestrowanego tankowania dla danego pojazdu. Próba rejestracji wpisu z wcześniejszą datą wyświetla w formularzu nieblokujące ostrzeżenie informujące o dacie ostatniego wpisu, umożliwiając jej zmianę lub zapis wpisu wstecznego.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-06</strong></td>
      <td>Numer rejestracyjny pojazdu w lokalnej bazie danych musi być unikalny (indeks <code>UNIQUE</code> na kolumnie <code>plate</code> w tabeli <code>vehicle</code>).</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-07</strong></td>
      <td>Każdy pojazd musi mieć od 1 do 2 różnych rodzajów źródeł zasilania, a pojemność każdego zbiornika lub baterii musi mieścić się w zakresie <code>1–300</code> (l lub kWh).</td>
    </tr>
  </tbody>
</table>
</div>

#### Powiązanie reguł biznesowych z wymaganiami funkcjonalnymi

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Reguła biznesowa</th>
      <th align="center">Powiązane wymaganie funkcjonalne</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>RB-01</strong></td>
      <td align="center">WF-02, WF-09</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-02</strong></td>
      <td align="center">WF-03</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-03</strong></td>
      <td align="center">WF-06</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-04</strong></td>
      <td align="center">WF-02</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-05</strong></td>
      <td align="center">WF-02</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-06</strong></td>
      <td align="center">WF-01</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-07</strong></td>
      <td align="center">WF-01, WF-02, WF-03</td>
    </tr>
  </tbody>
</table>
</div>

---

## 3. Modelowanie systemu i jego otoczenia

> Diagramy UML w tym rozdziale oraz w sekcji 5 odzwierciedlają stan aplikacji na moment zakończenia projektu uczelnianego. Późniejsze zmiany wprowadzane podczas rozwoju pod własny użytek (nowe filtry Historii, tryb całego garażu, klikalne szczegóły miesiąca w Analizach i okresowe sprawdzanie uprawnień) zostały opisane osobno w sekcji [10.3. Rozwój po zakończeniu projektu uczelnianego](#103-rozwój-po-zakończeniu-projektu-uczelnianego) bez przerysowywania gotowych diagramów.

W tym rozdziale przedstawiono projekt działania aplikacji w notacji UML na podstawie wymagań z sekcji [2. Opis biznesowy projektowanego systemu](#2-opis-biznesowy-projektowanego-systemu). Obejmuje on diagram przypadków użycia ze scenariuszami głównych operacji, diagramy aktywności dla rejestracji tankowania i wydatku, diagramy sekwencji pokazujące wymianę komunikatów oraz diagramy stanów wybranych obiektów.

### 3.1. Diagram przypadków użycia

Z aplikacją współpracują dwaj aktorzy:

- **Użytkownik** — kierowca lub właściciel pojazdu, który zapisuje tankowania i wydatki, przegląda statystyki zużycia paliwa oraz energii, zarządza pojazdami, konfiguruje ustawienia i ustawia przypomnienia.
- **System Android** — środowisko telefonu odpowiedzialne za obsługę zadań w tle (`AlarmManager`, `BroadcastReceiver`), odbudowę alarmów po restarcie (`BOOT_COMPLETED`) i wyświetlanie lokalnych powiadomień.

#### Zestawienie przypadków użycia

Wyodrębnione przypadki użycia systemu (`UC01`–`UC22`) wynikają z analizy celów aktorów oraz zakresu funkcjonalnego.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Identyfikator</th>
      <th align="left">Nazwa przypadku użycia</th>
      <th align="center">Aktor</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>UC01</strong></td><td>Dodaj profil pojazdu</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC02</strong></td><td>Edytuj profil pojazdu</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC03</strong></td><td>Usuń profil pojazdu</td><td align="center">Rozszerzający UC02</td></tr>
    <tr><td align="center"><strong>UC04</strong></td><td>Przełącz aktywny pojazd</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC05</strong></td><td>Zarejestruj tankowanie</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC06</strong></td><td>Zweryfikuj spójność danych tankowania</td><td align="center">Wykorzystywany przez UC05</td></tr>
    <tr><td align="center"><strong>UC07</strong></td><td>Oblicz średnie zużycie</td><td align="center">Rozszerzający UC05</td></tr>
    <tr><td align="center"><strong>UC08</strong></td><td>Skanuj paragon (OCR)</td><td align="center">Rozszerzający UC05</td></tr>
    <tr><td align="center"><strong>UC09</strong></td><td>Oblicz zasięg i zapotrzebowanie na trasę</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC10</strong></td><td>Zarejestruj wydatek eksploatacyjny</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC11</strong></td><td>Konfiguruj przypomnienia</td><td align="center">Rozszerzający UC10, UC15</td></tr>
    <tr><td align="center"><strong>UC12</strong></td><td>Wyzwól lokalne powiadomienie</td><td align="center">System Android</td></tr>
    <tr><td align="center"><strong>UC13</strong></td><td>Przeglądaj analizy i prognozę budżetu</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC14</strong></td><td>Przeglądaj historię wpisów</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC15</strong></td><td>Edytuj wpis w historii</td><td align="center">Rozszerzający UC14</td></tr>
    <tr><td align="center"><strong>UC16</strong></td><td>Usuń wpis z historii</td><td align="center">Rozszerzający UC15</td></tr>
    <tr><td align="center"><strong>UC17</strong></td><td>Eksportuj historię do CSV</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC18</strong></td><td>Importuj historię z CSV</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC19</strong></td><td>Przejdź instruktaż wprowadzający</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC20</strong></td><td>Personalizuj interfejs i dostępność</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC21</strong></td><td>Wyczyść wszystkie dane aplikacji</td><td align="center">Użytkownik</td></tr>
    <tr><td align="center"><strong>UC22</strong></td><td>Zgłoś błąd aplikacji</td><td align="center">Użytkownik</td></tr>
  </tbody>
</table>
</div>

#### Diagram i opis relacji

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/UseCaseDiagram1.png" alt="Diagram przypadków użycia" width="880"></p>

<p align="center"><em>Diagram przypadków użycia (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

Na diagramie zastosowano dwa rodzaje zależności:

- **Relacja «include»:** łączy rejestrację tankowania (`UC05`) ze sprawdzeniem spójności wpisanych danych (`UC06`), ponieważ kontrola przebiegu i kwot odbywa się przy każdym zapisie. Strzałka prowadzi od przypadku bazowego do dołączanego.
- **Relacje «extend»:** obejmują funkcje opcjonalne lub wywoływane w określonych sytuacjach (strzałka prowadzi od przypadku rozszerzającego do bazowego):
  - obliczenie średniego zużycia (`UC07`) i skanowanie paragonu (`UC08`) rozszerzają dodawanie tankowania (`UC05`),
  - konfiguracja przypomnień (`UC11`) rozszerza dodawanie wydatku (`UC10`) oraz edycję wpisu (`UC15`),
  - usunięcie profilu pojazdu (`UC03`) wynika z jego edycji (`UC02`), a usunięcie pojedynczego wpisu (`UC16`) z edycji pozycji w historii (`UC15`).

Pozostałe linie to asocjacje pokazujące udział Użytkownika oraz Systemu Android w poszczególnych działaniach.

#### Powiązanie wymagań funkcjonalnych z diagramem

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Wymaganie funkcjonalne</th>
      <th align="center">Aktor</th>
      <th align="center">Przypadek użycia</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>WF-01</strong></td><td>Dodawanie, edycja i usuwanie profili pojazdów (w tym kadrowanie zdjęcia 1:1).</td><td align="center">Użytkownik</td><td align="center">UC01, UC02, UC03</td></tr>
    <tr><td align="center"><strong>WF-02</strong></td><td>Rejestracja i walidacja spójności danych tankowania.</td><td align="center">Użytkownik</td><td align="center">UC05, UC06</td></tr>
    <tr><td align="center"><strong>WF-03</strong></td><td>Obliczanie średniego zużycia.</td><td align="center">------</td><td align="center">UC07</td></tr>
    <tr><td align="center"><strong>WF-04</strong></td><td>Wyliczanie zasięgu pojazdu i zapotrzebowania na planowaną trasę.</td><td align="center">Użytkownik</td><td align="center">UC09</td></tr>
    <tr><td align="center"><strong>WF-05</strong></td><td>Rejestracja wydatków eksploatacyjnych z kategoriami i cyklicznością.</td><td align="center">Użytkownik</td><td align="center">UC10</td></tr>
    <tr><td align="center"><strong>WF-06</strong></td><td>Planowanie przypomnień hybrydowych i wyzwalanie powiadomień w tle.</td><td align="center">Użytkownik / System Android</td><td align="center">UC11, UC12</td></tr>
    <tr><td align="center"><strong>WF-07</strong></td><td>Przeglądanie miesięcznej prognozy wydatków.</td><td align="center">Użytkownik</td><td align="center">UC13</td></tr>
    <tr><td align="center"><strong>WF-08</strong></td><td>Przełączanie aktywnego widoku między pojazdami.</td><td align="center">Użytkownik</td><td align="center">UC04</td></tr>
    <tr><td align="center"><strong>WF-09</strong></td><td>Przeglądanie, filtrowanie, edycja i usuwanie wpisów historii eksploatacji.</td><td align="center">Użytkownik</td><td align="center">UC14, UC15, UC16</td></tr>
    <tr><td align="center"><strong>WF-10</strong></td><td>Zapis i odczyt danych w lokalnej bazie offline.</td><td align="center">------</td><td align="center">UC01–UC03, UC05, UC10, UC14–UC18, UC21</td></tr>
    <tr><td align="center"><strong>WF-11</strong></td><td>Skanowanie paragonu i odczyt danych przez moduł OCR (w tym wiele paliw).</td><td align="center">Użytkownik</td><td align="center">UC08</td></tr>
    <tr><td align="center"><strong>WF-12</strong></td><td>Eksport oraz atomowy import historii z pliku CSV (41 kolumn).</td><td align="center">Użytkownik</td><td align="center">UC17, UC18</td></tr>
    <tr><td align="center"><strong>WF-13</strong></td><td>Ekran pustego garażu i 12-krokowy instruktaż wprowadzający.</td><td align="center">Użytkownik</td><td align="center">UC19</td></tr>
    <tr><td align="center"><strong>WF-14</strong></td><td>Personalizacja języka (PL/EN), motywu MD3, skali UI i trybu Dostępności.</td><td align="center">Użytkownik</td><td align="center">UC20</td></tr>
    <tr><td align="center"><strong>WF-15</strong></td><td>Adaptacyjny układ ekranów dla smartfonów i tabletów (<code>&gt;= 320 dp</code>).</td><td align="center">------</td><td align="center">Właściwość przekrojowa GUI (UC01–UC22)</td></tr>
    <tr><td align="center"><strong>WF-16</strong></td><td>Czyszczenie całej bazy danych z potwierdzeniem i opcjonalną biometrią.</td><td align="center">Użytkownik</td><td align="center">UC21</td></tr>
    <tr><td align="center"><strong>WF-17</strong></td><td>Opcjonalne ręczne zgłaszanie błędów (do 2 zrzutów ekranu).</td><td align="center">Użytkownik</td><td align="center">UC22</td></tr>
  </tbody>
</table>
</div>

#### Szczegółowe specyfikacje przypadków użycia

##### Przypadek użycia UC05: Zarejestruj tankowanie

Ten scenariusz opisuje dodanie nowego tankowania lub ładowania wraz ze sprawdzeniem poprawności danych, aktualizacją licznika, wyliczeniem średniego zużycia przy pełnym baku oraz sprawdzeniem progów serwisowych.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Element</th>
      <th align="left">Opis</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><strong>Identyfikator</strong></td><td>UC05</td></tr>
    <tr><td><strong>Nazwa</strong></td><td>Zarejestruj tankowanie</td></tr>
    <tr><td><strong>Aktor główny</strong></td><td>Użytkownik</td></tr>
    <tr><td><strong>Cel</strong></td><td>Wprowadzenie danych o nowym tankowaniu lub ładowaniu, weryfikacja ich spójności, aktualizacja stanu licznika pojazdu, opcjonalne obliczenie średniego zużycia paliwa/energii oraz weryfikacja alertów przebiegowych serwisu.</td></tr>
    <tr><td><strong>Warunki początkowe</strong></td><td>Aplikacja jest uruchomiona, a w systemie istnieje co najmniej jeden aktywny profil pojazdu.</td></tr>
    <tr><td><strong>Powiązania</strong></td><td>«include» UC06 — Zweryfikuj spójność danych tankowania; «extend» UC07 — Oblicz średnie zużycie; «extend» UC08 — Skanuj paragon (OCR)</td></tr>
    <tr><td><strong>Warunki końcowe — sukces</strong></td><td>Nowy wpis tankowania został zapisany w bazie danych, stan licznika pojazdu zaktualizowany, alerty przebiegowe (<code>&lt;= 1 000 km</code>) zostały sprawdzone, a w przypadku tankowania do pełna (z zachowaną ciągłością wpisów) wyliczono średnie spalanie dla wybranego źródła zasilania.</td></tr>
    <tr><td><strong>Warunki końcowe — niepowodzenie</strong></td><td>Wpis nie został zapisany. System wyświetlił komunikat o błędzie walidacji i pozostawił formularz do poprawy.</td></tr>
  </tbody>
</table>
</div>

**Przebieg główny UC05:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Krok</th>
      <th align="left">Działanie aktora</th>
      <th align="left">Odpowiedź systemu</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>1</strong></td><td>Wybiera opcję dodania nowego tankowania.</td><td>Wyświetla formularz z podpowiedzią bieżącej daty, ostatniego stanu licznika oraz domyślnie zaznaczonym ostatnio tankowanym źródłem zasilania.</td></tr>
    <tr><td align="center"><strong>2</strong></td><td>Potwierdza lub zmienia źródło zasilania oraz wprowadza stan licznika, ilość paliwa/energii i łączny koszt (ręcznie lub skanując paragon przez OCR — UC08).</td><td>Na bieżąco przelicza trzecią wartość na podstawie dowolnych dwóch wpisanych (RB-04) oraz aktualizuje podgląd szacowanego spalania.</td></tr>
    <tr><td align="center"><strong>3</strong></td><td>Zatwierdza formularz przyciskiem zapisu.</td><td>Weryfikuje spójność danych (UC06: RB-01, RB-04, RB-05) oraz wylicza średnie spalanie przy tankowaniu do pełna (UC07, RB-02).</td></tr>
    <tr><td align="center"><strong>4</strong></td><td>---</td><td>Zapisuje wpis w lokalnej bazie danych (WF-10), aktualizuje stan licznika pojazdu i uruchamia kontrolę progów serwisowych (<code>checkOdometerReminders</code>, <code>&lt;= 1 000 km</code>).</td></tr>
    <tr><td align="center"><strong>5</strong></td><td>---</td><td>Wyświetla potwierdzenie zapisu, prezentuje wyliczone spalanie i odświeża ekran główny.</td></tr>
  </tbody>
</table>
</div>

**Scenariusze alternatywne i wyjątkowe UC05:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Krok</th>
      <th align="left">Działanie aktora</th>
      <th align="left">Odpowiedź systemu</th>
    </tr>
  </thead>
  <tbody>
    <tr><td colspan="3"><strong>Wariant A1 — Stan licznika mniejszy lub równy poprzedniemu (po kroku 3, RB-01)</strong></td></tr>
    <tr><td align="center"><strong>A1.1</strong></td><td>---</td><td>Wykrywa, że wprowadzony stan licznika jest mniejszy lub równy wartości z poprzedniego wpisu.</td></tr>
    <tr><td align="center"><strong>A1.2</strong></td><td>---</td><td>Blokuje zapis, podświetla pole przebiegu i wyświetla komunikat błędu.</td></tr>
    <tr><td align="center"><strong>A1.3</strong></td><td>Poprawia wartość przebiegu w formularzu.</td><td>Aktualizuje dane w formularzu i przelicza brakującą wartość kwotową (RB-04).</td></tr>
    <tr><td align="center"><strong>A1.4</strong></td><td>Ponownie zatwierdza formularz przyciskiem zapisu.</td><td>Powraca do weryfikacji w kroku 3 przebiegu głównego.</td></tr>
    <tr><td colspan="3"><strong>Wariant A2 — Rejestracja z datą wsteczną (w trakcie kroku 2–3, RB-05)</strong></td></tr>
    <tr><td align="center"><strong>A2.1</strong></td><td>Wybiera datę wcześniejszą niż data ostatniego zapisanego wpisu.</td><td>Wykrywa datę wsteczną (porównywana jest sama data) i wyświetla w formularzu nieblokujący baner ostrzegawczy.</td></tr>
    <tr><td align="center"><strong>A2.2</strong></td><td>Koryguje datę na bieżącą albo zatwierdza zapis z wybraną datą.</td><td>Przy korekcie ukrywa ostrzeżenie; przy zatwierdzeniu przechodzi do walidacji w kroku 3 i zapisu w kroku 4.</td></tr>
    <tr><td colspan="3"><strong>Wariant A3 — Niepełny lub wielopaliwowy odczyt danych z paragonu (w trakcie kroku 2, UC08)</strong></td></tr>
    <tr><td align="center"><strong>A3.1</strong></td><td>Wykonuje zdjęcie paragonu aparatem (URI zdjęcia zachowywane w <code>rememberSaveable</code>).</td><td>Moduł OCR rekonstruuje wiersze paragonu i wykrywa wartości paliwowe; przy wielu pozycjach na paragonie dla auta dwuźródłowego pokazuje wybór właściwego paliwa.</td></tr>
    <tr><td align="center"><strong>A3.2</strong></td><td>Wybiera pozycję paliwową (jeśli wykryto wiele), powtarza zdjęcie albo ręcznie poprawia pola (WF-11).</td><td>Uzupełnia rozpoznane wartości w formularzu i na bieżąco przelicza trzecią wartość kwotową (RB-04).</td></tr>
    <tr><td align="center"><strong>A3.3</strong></td><td>Zatwierdza uzupełniony formularz przyciskiem zapisu.</td><td>Powraca do weryfikacji w kroku 3 przebiegu głównego.</td></tr>
    <tr><td colspan="3"><strong>Wariant A4 — Oznaczenie pominiętego tankowania (w trakcie kroku 2, RB-02)</strong></td></tr>
    <tr><td align="center"><strong>A4.1</strong></td><td>Zaznacza w formularzu opcję pominięcia poprzedniego tankowania.</td><td>Oznacza wpis jako rozpoczynający nowy cykl pomiaru spalania.</td></tr>
    <tr><td align="center"><strong>A4.2</strong></td><td>Zatwierdza formularz przyciskiem zapisu.</td><td>Pomija wyliczenie średniego spalania (UC07, RB-02) i przechodzi do zapisu w kroku 4.</td></tr>
  </tbody>
</table>
</div>

##### Przypadek użycia UC10: Zarejestruj wydatek eksploatacyjny

Ten scenariusz opisuje dodanie kosztu utrzymania pojazdu (w tym wydatku cyklicznego) oraz opcjonalne ustawienie przypomnień według daty z godziną lub progu przebiegu.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Element</th>
      <th align="left">Opis</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><strong>Identyfikator</strong></td><td>UC10</td></tr>
    <tr><td><strong>Nazwa</strong></td><td>Zarejestruj wydatek eksploatacyjny</td></tr>
    <tr><td><strong>Aktor główny</strong></td><td>Użytkownik</td></tr>
    <tr><td><strong>Cel</strong></td><td>Ewidencja kosztu eksploatacyjnego (naprawa, ubezpieczenie, badanie techniczne, leasing, inne) wraz z opcjonalną cyklicznością oraz możliwością zaplanowania przypomnienia według daty z godziną lub przebiegu.</td></tr>
    <tr><td><strong>Warunki początkowe</strong></td><td>Aplikacja jest uruchomiona, a w systemie istnieje co najmniej jeden aktywny profil pojazdu.</td></tr>
    <tr><td><strong>Powiązania</strong></td><td>«extend» UC11 — Konfiguruj przypomnienia</td></tr>
    <tr><td><strong>Warunki końcowe — sukces</strong></td><td>Wydatek został zapisany w bazie danych, ewentualne alarmy czasowe zarejestrowano przez <code>AlarmManager.setAndAllowWhileIdle()</code>, a progi przebiegowe serwisu zostały sprawdzone.</td></tr>
    <tr><td><strong>Warunki końcowe — niepowodzenie</strong></td><td>Wydatek nie został zapisany. System wyświetlił komunikat o brakujących lub błędnych danych formularza.</td></tr>
  </tbody>
</table>
</div>

**Przebieg główny UC10:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Krok</th>
      <th align="left">Działanie aktora</th>
      <th align="left">Odpowiedź systemu</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>1</strong></td><td>Przechodzi do modułu kosztów i wybiera dodanie nowego wydatku.</td><td>Wyświetla formularz wydatku (kategoria, kwota, data, opcjonalna cykliczność oraz sekcja przypomnień).</td></tr>
    <tr><td align="center"><strong>2</strong></td><td>Wybiera kategorię wydatku, podaje kwotę, datę, opcjonalną cykliczność (tygodnie / miesiące / lata i data końca) oraz ewentualny termin lub docelowy przebieg kolejnego zdarzenia.</td><td>Sprawdza poprawność pól, a po podaniu przyszłego terminu proponuje domyślne przypomnienie (7 dni wcześniej o 09:00 lub zgodnie z Ustawieniami, RB-03).</td></tr>
    <tr><td align="center"><strong>3</strong></td><td>Opcjonalnie włącza i konfiguruje przypomnienia według daty z godziną i minutami lub progu przebiegu (UC11).</td><td>Udostępnia edycję daty, wybór godziny (<code>TimePicker</code>), konfigurację progu przebiegu oraz dodanie kolejnych powiadomień.</td></tr>
    <tr><td align="center"><strong>4</strong></td><td>Zatwierdza formularz przyciskiem zapisu.</td><td>Zapisuje wydatek w lokalnej bazie (WF-10), rejestruje alarmy czasowe w systemie Android oraz sprawdza progi przebiegowe serwisu (<code>&lt;= 1 000 km</code>).</td></tr>
    <tr><td align="center"><strong>5</strong></td><td>---</td><td>Wyświetla potwierdzenie zapisu i odświeża listę wydatków.</td></tr>
  </tbody>
</table>
</div>

**Scenariusze alternatywne i wyjątkowe UC10:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Krok</th>
      <th align="left">Działanie aktora</th>
      <th align="left">Odpowiedź systemu</th>
    </tr>
  </thead>
  <tbody>
    <tr><td colspan="3"><strong>Wariant A1 — Rejestracja wydatku bez planowania przypomnień (w trakcie kroku 3)</strong></td></tr>
    <tr><td align="center"><strong>A1.1</strong></td><td>Pozostawia opcję przypomnień wyłączoną (np. wydatek jednorazowy).</td><td>Pomija konfigurację powiadomienia (UC11) i oczekuje na zatwierdzenie.</td></tr>
    <tr><td align="center"><strong>A1.2</strong></td><td>Zatwierdza formularz przyciskiem zapisu.</td><td>Zapisuje wydatek w lokalnej bazie (WF-10) bez planowania powiadomień.</td></tr>
    <tr><td align="center"><strong>A1.3</strong></td><td>---</td><td>Przechodzi do potwierdzenia zapisu w kroku 5 przebiegu głównego.</td></tr>
    <tr><td colspan="3"><strong>Wariant A2 — Brakujące lub błędne dane formularza (po kroku 2)</strong></td></tr>
    <tr><td align="center"><strong>A2.1</strong></td><td>---</td><td>Wykrywa brak wymaganych pól lub niepoprawną kwotę podczas walidacji danych.</td></tr>
    <tr><td align="center"><strong>A2.2</strong></td><td>---</td><td>Blokuje przejście dalej i wyświetla komunikat o błędzie w formularzu.</td></tr>
    <tr><td align="center"><strong>A2.3</strong></td><td>Uzupełnia brakujące pola i poprawia błędne wartości.</td><td>Powraca do ponownej walidacji w kroku 2 przebiegu głównego.</td></tr>
    <tr><td colspan="3"><strong>Wariant A3 — Wyłączone powiadomienia systemowe przy zapisie przypomnienia (przed krokiem 4)</strong></td></tr>
    <tr><td align="center"><strong>A3.1</strong></td><td>Zatwierdza wydatek z aktywnym przypomnieniem, gdy powiadomienia są wyłączone w Ustawieniach lub systemie.</td><td>Wyświetla dialog z pytaniem, czy włączyć powiadomienia od razu, czy zapisać przypomnienie jako nieaktywne w bazie.</td></tr>
    <tr><td align="center"><strong>A3.2</strong></td><td>Włącza powiadomienia albo wybiera zapis jako nieaktywne.</td><td>W pierwszym przypadku zapisuje i planuje alarm; w drugim zapisuje wpis w stanie <em>Skonfigurowane</em>.</td></tr>
  </tbody>
</table>
</div>

### 3.2. Diagramy aktywności

Poniżej opracowano dwa diagramy aktywności UML obrazujące przepływ czynności, podział ról między partycjami (**Użytkownik** oraz **System**) oraz warunki decyzyjne dla przypadków użycia: rejestracji tankowania (`UC05`) oraz rejestracji wydatku eksploatacyjnego (`UC10`).

#### Diagram aktywności procesu rejestracji tankowania (UC05)

Diagram aktywności pokazuje krok po kroku rejestrację tankowania w podziale na dwie partycje: **Użytkownik** oraz **System**:

1. Proces zaczyna się na ekranie głównym aplikacji.
2. Użytkownik wybiera dodanie nowego tankowania, a system otwiera formularz z domyślnie zaznaczonym pierwszym źródłem zasilania pojazdu.
3. Następnie pojawia się decyzja o skanowaniu paragonu:
   - jeśli użytkownik wybierze skanowanie, robi zdjęcie paragonu (URI zapisane w `rememberSaveable`), a system rekonstruuje wiersze przez OCR. Gdy dla auta dwuźródłowego wykryto jedno pasujące paliwo, wybiera je automatycznie (`ocrNotice`); przy wielu dopasowaniach lub braku jednoznacznego dopasowania użytkownik wskazuje pozycję z listy. Po uzupełnieniu pól można powtórzyć zdjęcie albo przejść do ręcznej edycji (wariant A3);
   - w przeciwnym razie użytkownik od razu wpisuje dane ręcznie.
4. Przy wpisywaniu ilości lub ceny system przelicza koszt, a przy wpisywaniu kosztu przelicza brakującą cenę lub ilość; na bieżąco aktualizuje też podgląd szacowanego spalania (dla tankowań do pełna bez pominięcia poprzedniego wpisu). Jeśli wybrano datę wcześniejszą niż ostatni wpis, system wyświetla nieblokujący baner ostrzegawczy (wariant A2).
5. Po zatwierdzeniu formularza system sprawdza poprawność pól (`przebieg >= 0`, dodatnie wartości ilości, ceny i kosztu):
   - w razie błędu wyświetla komunikat w formularzu i wraca do poprawy (wariant A1);
   - gdy dane są poprawne, przechodzi do zapisu.
6. Na końcu system zapisuje wpis w transakcji bazy Room (bieżący przebieg pojazdu jest wyliczany dynamicznie z zapisanych wpisów i przebiegu początkowego), sprawdza progi przebiegowe serwisu (`<= 1 000 km`), wyświetla potwierdzenie i odświeża widok.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Activitydiagram1.png" alt="Diagram aktywności procesu rejestracji tankowania (UC05)" width="880"></p>

<p align="center"><em>Diagram aktywności procesu rejestracji tankowania (UC05, opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

#### Diagram aktywności procesu rejestracji wydatku eksploatacyjnego (UC10)

Drugi diagram aktywności przedstawia dodawanie wydatku w partycjach **Użytkownik** oraz **System**:

1. Użytkownik znajduje się w module kosztów i wybiera dodanie nowego wydatku.
2. System wyświetla formularz, w którym użytkownik uzupełnia kategorię, kwotę oraz datę. Dla kategorii `LEASING` i `OTHER` dostępna jest cykliczność (`WEEKLY`, `MONTHLY`, `YEARLY` lub `CUSTOM` z jednostką i datą końca, domyślnie `MONTHLY`), a dla kategorii `SERVICE` opcjonalny próg przebiegu następnego serwisu.
3. System domyślnie proponuje przypomnienie (7 dni przed terminem o godz. 09:00 lub zgodnie z Ustawieniami). Użytkownik może dodać własne przypomnienia z wyborem daty oraz godziny i minut (`TimePicker`).
4. Po zatwierdzeniu formularza sprawdzana jest poprawność pól:
   - w razie błędów system pokazuje komunikat (wariant A2) i wraca do poprawy formularza;
   - gdy dane są poprawne, sprawdzany jest stan powiadomień.
5. Jeśli powiadomienia są wyłączone w aplikacji lub brakuje uprawnienia systemowego Android 13+, pojawia się dialog z pytaniem, czy włączyć je od razu, czy zapisać wpis bez planowania alarmu (wariant A3).
6. Na końcu system zapisuje wydatek i przypomnienia w transakcji bazy Room, planuje aktywne alarmy przez `AlarmManager.setAndAllowWhileIdle()`, sprawdza progi przebiegowe serwisu (`<= 1 000 km`), wyświetla potwierdzenie i odświeża listę.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Activitydiagram2.png" alt="Diagram aktywności procesu rejestracji wydatku eksploatacyjnego (UC10)" width="880"></p>

<p align="center"><em>Diagram aktywności procesu rejestracji wydatku eksploatacyjnego (UC10, opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

### 3.3. Diagramy sekwencji

Diagramy sekwencji pokazują kolejność wymiany komunikatów między użytkownikiem, komponentami systemu i systemem operacyjnym Android w czasie trwania operacji.

#### Diagram sekwencji procesu rejestracji tankowania (UC05)

Poniżej przedstawiono rejestrację tankowania z użyciem komunikatów synchronicznych oraz zwrotnych. Obejmuje on opcjonalne skanowanie paragonu z pętlą powtórzeń (`opt` i `loop`) oraz dwie alternatywne ścieżki po walidacji danych (`alt`).

Główne elementy diagramu to:

- `Użytkownik` (_actor_) — inicjuje dodanie tankowania, skanuje paragon, wybiera paliwo (przy wielu dopasowaniach) i wpisuje dane;
- `FuelFormScreen` (_boundary_) — obsługuje formularz, zachowuje URI zdjęcia w `rememberSaveable`, przelicza pole zależne, wyświetla nieblokujący baner dla daty wstecznej oraz waliduje pola przy zapisie;
- `OcrHelper / ReceiptParser` (_control_) — rekonstruuje wiersze paragonu ze zdjęcia i rozpoznaje pozycje paliwowe;
- `ConsumptionCalculator` (_control_) — na bieżąco wylicza podgląd średniego spalania przy tankowaniu do pełna;
- `AppViewModel` (_control_) — zleca zapis tankowania i sprawdza progi serwisowe (`<= 1 000 km`, gdy powiadomienia są włączone);
- `MotoLogRepository` (_control_) — zapisuje wpis tankowania w transakcji bazy SQLite.

Przebieg interakcji:

- Użytkownik wybiera dodanie nowego tankowania, a ekran formularza wyświetla pola z domyślnie zaznaczonym pierwszym źródłem zasilania pojazdu.
- Opcjonalnie (fragment `opt`) użytkownik uruchamia skanowanie paragonu; `OcrHelper` w pętli (`loop`) rekonstruuje wiersze ze zdjęcia, a `FuelFormScreen` wywołuje `ReceiptParser.parseAll()` i dopasowuje pozycję paliwową (przy jednym dopasowaniu automatycznie z komunikatem `ocrNotice`, w pozostałych przypadkach z dialogiem wyboru).
- Użytkownik wpisuje lub koryguje dane, a `FuelFormScreen` przelicza pole zależne i na żywo wylicza podgląd spalania przez `ConsumptionCalculator` (dla tankowań do pełna bez pominięcia poprzedniego wpisu). Dla daty wcześniejszej niż ostatni wpis pojawia się nieblokujący baner ostrzegawczy.
- Po zatwierdzeniu `FuelFormScreen.save()` waliduje pola (`przebieg >= 0`, dodatnie wartości ilości, ceny i kosztu):
  - **a) Błąd walidacji:** formularz wyświetla komunikat i blokuje zapis.
  - **b) Dane poprawne:** `AppViewModel.saveRefueling()` zleca zapis w transakcji bazy Room przez `MotoLogRepository`, następnie warunkowo (przy włączonych powiadomieniach) wywołuje `checkOdometerReminders(vehicleId)` (próg `<= 1 000 km`), a formularz wyświetla potwierdzenie i odświeża widok.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Sequencediagram1.png" alt="Diagram sekwencji procesu rejestracji tankowania (UC05)" width="880"></p>

<p align="center"><em>Diagram sekwencji procesu rejestracji tankowania (UC05, opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

#### Diagram sekwencji procesu rejestracji wydatku i przypomnień (UC10)

Poniżej przedstawiono przepływ komunikatów podczas dodawania wydatku eksploatacyjnego, konfiguracji przypomnień według daty lub przebiegu oraz późniejszego wyświetlania lokalnych powiadomień. Diagram łączy synchroniczny zapis w bazie z asynchronicznym ustawianiem alarmów w systemie Android i korzysta z fragmentów `break`, `opt` oraz `loop`.

Główne elementy diagramu to:

- `Użytkownik` (_actor_) — wybiera kategorię wydatku, wpisuje dane, opcjonalnie ustawia przypomnienia i odbiera powiadomienia;
- `ExpenseFormScreen` (_boundary_) — ekran formularza sprawdzający poprawność pól, proponujący domyślny termin przypomnienia i obsługujący dialog przy wyłączonych powiadomieniach;
- `AppViewModel` (_control_) — kontroler koordynujący zapis wydatku z przypomnieniami, rejestrację alarmów oraz ocenę alertów przebiegowych;
- `MotoLogRepository` (_control_) — warstwa zapisująca wydatek, jego szczegóły i listę przypomnień w transakcji bazy SQLite oraz przesuwająca cykliczne przypomnienia (`advanceRecurringReminderAfterFire`);
- `ReminderScheduler` / `OdometerReminderEvaluator` (_control_) — moduły zlecające alarmy przez `AlarmManager.setAndAllowWhileIdle()` i oceniające progi przebiegu (`<= 1 000 km`);
- `ReminderReceiver` / `BootReceiver` (_control_) — odbiorniki obsługujące wywołanie alarmu, przesunięcie kolejnego terminu cyklicznego oraz odtworzenie alarmów po restarcie telefonu;
- `System Android` (_actor_) — zewnętrzny system rejestrujący alarmy oraz wyświetlający lokalne powiadomienia.

Przebieg interakcji:

- Użytkownik wybiera dodanie nowego wydatku i otrzymuje formularz z domyślnie aktywnym przypomnieniem (7 dni przed terminem o 09:00 lub zgodnie z Ustawieniami).
- Dla kategorii `LEASING` i `OTHER` dostępna jest cykliczność (`WEEKLY`, `MONTHLY`, `YEARLY` lub `CUSTOM` z jednostką i datą końca), a dla kategorii `SERVICE` osobne pole progu przebiegu następnego serwisu (`<= 1 000 km`).
- Po wprowadzeniu danych ekran sprawdza ich poprawność; jeśli pola są puste lub błędne (fragment `break`), wyświetla komunikat o błędzie i przerywa zapis.
- Gdy istnieją przypomnienia, a powiadomienia są wyłączone w aplikacji lub brakuje uprawnienia Android 13+, przed zapisem wyświetlany jest dialog z pytaniem o ich włączenie albo zapis bez alarmu.
- Po zatwierdzeniu przy edycji istniejącego wpisu `AppViewModel` anuluje stare alarmy (`ReminderScheduler.cancel()`), a `MotoLogRepository` zapisuje wydatek i przypomnienia w transakcji bazy SQLite.
- Przy włączonych powiadomieniach kontroler w pętli (`loop`) zleca `ReminderScheduler` ustawienie każdego przyszłego alarmu przez `AlarmManager.setAndAllowWhileIdle()`, a po zapisie uruchamia `checkOdometerReminders(vehicleId)`.
- Formularz wyświetla potwierdzenie zapisu i odświeża listę wydatków.
- Po nadejściu zaplanowanej daty i godziny `ReminderReceiver` (przy włączonych powiadomieniach) wyświetla lokalne powiadomienie, a dla przypomnień cyklicznych wywołuje `advanceRecurringReminderAfterFire`, planując kolejny termin. Po restarcie urządzenia `BootReceiver` wywołuje `syncRecurringReminders()` i odtwarza aktywne alarmy.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Sequencediagram2.png" alt="Diagram sekwencji procesu rejestracji wydatku i przypomnień (UC10)" width="880"></p>

<p align="center"><em>Diagram sekwencji procesu rejestracji wydatku i przypomnień (UC10, opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

### 3.4. Diagramy stanów

Poniżej przedstawiono diagramy stanów dla trzech wybranych obiektów aplikacji: profilu pojazdu, sesji eksportu i importu pliku CSV oraz przypomnienia eksploatacyjnego. Pokazują one, w jakich stanach znajduje się obiekt oraz jakie zdarzenia powodują przejścia między nimi.

#### Diagram stanów profilu pojazdu

Profil pojazdu przechodzi w bazie aplikacji przez kilka stanów zależnych od poprawności formularza i wyboru użytkownika:

1. Rozpoczyna od utworzenia nowego wpisu (z opcjonalnym wyborem i kadrowaniem zdjęcia 1:1 w `VehiclePhotoCropDialog`).
2. Po zapisaniu poprawnych danych od razu staje się pojazdem aktywnym na ekranie głównym.
3. W razie brakujących pól wymaganych lub duplikatu numeru rejestracyjnego trafia do stanu błędu walidacji, skąd po poprawkach wraca do formularza (używane w tankowaniach źródło zasilania jest automatycznie zachowywane w bazie podczas zapisu).
4. Przy przełączeniu na inny samochód przechodzi w stan nieaktywny, a z listy pojazdów można go ponownie wskazać jako aktywny albo otworzyć do edycji.
5. Z poziomu edycji (z zablokowanym przebiegiem początkowym) użytkownik może zmienić i wykadrować zdjęcie (stary plik jest usuwany przy zapisie) lub usunąć profil po potwierdzeniu w oknie dialogowym.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Statemachinediagram1.png" alt="Diagram stanów profilu pojazdu" width="820"></p>

<p align="center"><em>Diagram stanów profilu pojazdu (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Stan początkowy</th>
      <th align="left">Zdarzenie / warunek</th>
      <th align="left">Stan docelowy</th>
    </tr>
  </thead>
  <tbody>
    <tr><td>Brak profilu</td><td>Dodanie pojazdu</td><td>Tworzenie profilu</td></tr>
    <tr><td>Tworzenie profilu / Edycja profilu</td><td>Wybór nowego zdjęcia</td><td>Kadrowanie zdjęcia 1:1</td></tr>
    <tr><td>Kadrowanie zdjęcia 1:1</td><td>Zastosuj / Anuluj</td><td>Tworzenie profilu / Edycja profilu</td></tr>
    <tr><td>Tworzenie profilu</td><td>Zapis [dane poprawne]</td><td>Aktywny</td></tr>
    <tr><td>Tworzenie profilu / Edycja profilu</td><td>Zapis [błąd walidacji lub duplikat numeru rej.]</td><td>Błąd walidacji</td></tr>
    <tr><td>Błąd walidacji</td><td>Poprawa danych</td><td>Tworzenie profilu / Edycja profilu</td></tr>
    <tr><td>Aktywny</td><td>Wybór innego pojazdu</td><td>Nieaktywny</td></tr>
    <tr><td>Nieaktywny</td><td>Wskazanie pojazdu na liście</td><td>Aktywny</td></tr>
    <tr><td>Aktywny / Nieaktywny</td><td>Wybór edycji danych</td><td>Edycja profilu</td></tr>
    <tr><td>Edycja profilu</td><td>Zapis poprawnych zmian lub Anuluj</td><td>Aktywny / Nieaktywny</td></tr>
    <tr><td>Edycja profilu</td><td>Wybór usunięcia pojazdu</td><td>Potwierdzenie usunięcia</td></tr>
    <tr><td>Potwierdzenie usunięcia</td><td>Anuluj</td><td>Edycja profilu</td></tr>
    <tr><td>Potwierdzenie usunięcia</td><td>Potwierdź [usunięcie kaskadowe i pliku zdjęcia]</td><td>Pojazd usunięty</td></tr>
  </tbody>
</table>
</div>

#### Diagram stanów sesji eksportu i importu CSV

Sesja transferu pliku CSV obsługuje eksport historii na urządzenie oraz scalający import danych z kopii zapasowej (41 kolumn) w jednej transakcji Room:

1. Przy eksporcie użytkownik najpierw wybiera w oknie dialogowym zakres pojazdów, po czym wskazuje miejsce zapisu w systemowym selektorze plików (SAF) i zapisuje plik CSV.
2. Przy imporcie sesja od razu otwiera systemowy selektor plików (SAF); anulowanie wyboru wraca do stanu oczekiwania.
3. Pusty lub nieczytelny plik od razu zgłasza błąd odczytu; poprawny plik buduje podgląd z liczbą pojazdów i wpisów do scalenia (nowe są dopisywane, a istniejące o tym samym `entry_id` aktualizowane lub pomijane, gdy są identyczne).
4. Podczas importu aplikacja ustawia stan ładowania (`importingCsv = true`) i wykonuje zapis w transakcji bazy danych (`withTransaction`).
5. Operacja kończy się komunikatem o powodzeniu albo o błędzie transferu z wycofaniem transakcji.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Statemachinediagram2.png" alt="Diagram stanów sesji eksportu i importu CSV" width="820"></p>

<p align="center"><em>Diagram stanów sesji eksportu i importu CSV (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Stan początkowy</th>
      <th align="left">Zdarzenie / warunek</th>
      <th align="left">Stan docelowy</th>
    </tr>
  </thead>
  <tbody>
    <tr><td>Start sesji CSV</td><td>Uruchomienie eksportu lub importu</td><td>Bezczynny</td></tr>
    <tr><td>Bezczynny</td><td>Kliknięcie Eksport do CSV</td><td>Wybór zakresu eksportu</td></tr>
    <tr><td>Wybór zakresu eksportu</td><td>Anuluj</td><td>Bezczynny</td></tr>
    <tr><td>Wybór zakresu eksportu / Bezczynny</td><td>Potwierdzenie eksportu / Kliknięcie Import z CSV</td><td>Wybór pliku SAF</td></tr>
    <tr><td>Wybór pliku SAF</td><td>Anulowanie wyboru</td><td>Bezczynny</td></tr>
    <tr><td>Wybór pliku SAF</td><td>Wskazanie miejsca zapisu CSV</td><td>Zapis pliku CSV</td></tr>
    <tr><td>Wybór pliku SAF</td><td>Wskazanie niepustego pliku CSV</td><td>Odczyt i podgląd CSV</td></tr>
    <tr><td>Wybór pliku SAF / Odczyt i podgląd CSV</td><td>Plik pusty lub błąd odczytu</td><td>Błąd transferu</td></tr>
    <tr><td>Odczyt i podgląd CSV</td><td>Podgląd gotowy</td><td>Oczekiwanie na potwierdzenie</td></tr>
    <tr><td>Oczekiwanie na potwierdzenie</td><td>Anuluj</td><td>Bezczynny</td></tr>
    <tr><td>Oczekiwanie na potwierdzenie</td><td>Importuj [liczba wpisów &gt; 0]</td><td>Przetwarzanie transakcji</td></tr>
    <tr><td>Zapis pliku CSV / Przetwarzanie transakcji</td><td>Błąd zapisu [wycofanie transakcji]</td><td>Błąd transferu</td></tr>
    <tr><td>Zapis pliku CSV / Przetwarzanie transakcji</td><td>Zapis zakończony sukcesem</td><td>Zakończono sukcesem</td></tr>
    <tr><td>Błąd transferu / Zakończono sukcesem</td><td>Zamknięcie komunikatu</td><td>Koniec sesji CSV</td></tr>
  </tbody>
</table>
</div>

#### Diagram stanów przypomnienia eksploatacyjnego

Przypomnienie eksploatacyjne towarzyszy wydatkom powiązanym z datą i godziną (oraz osobno progowi przebiegu serwisu `<= 1 000 km`, wyliczanemu przy zapisie z deduplikacją po `notifiedOdometerKeys`):

1. Podczas tworzenia wydatku z terminem aplikacja proponuje domyślne przypomnienie (7 dni wcześniej o 09:00 lub zgodnie z Ustawieniami); przed zapisem można je jedynie wyłączyć, a po zapisie edytować.
2. Po zapisie przypomnienie zostaje zaplanowane przez `AlarmManager.setAndAllowWhileIdle()` albo zapisane jako nieaktywne (_Skonfigurowane_), zależnie od ustawień powiadomień.
3. Po nadejściu wskazanej daty i godziny system wyświetla lokalne powiadomienie.
4. Przypomnienia cykliczne (`WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM` przed `endDate`) po wyzwoleniu wyznaczają kolejny termin i wracają do stanu _Zaplanowane_. Jednorazowe (oraz ostatnie cykliczne po osiągnięciu `endDate`) pozostają w bazie i po upływie terminu przechodzą w stan _Przeterminowane_, aż użytkownik je zedytuje lub usunie.
5. Użytkownik może w dowolnym momencie zmienić parametry zapisanego przypomnienia albo usunąć je razem z wydatkiem.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Statemachinediagram4.png" alt="Diagram stanów przypomnienia eksploatacyjnego" width="820"></p>

<p align="center"><em>Diagram stanów przypomnienia eksploatacyjnego (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Stan początkowy</th>
      <th align="left">Zdarzenie / warunek</th>
      <th align="left">Stan docelowy</th>
    </tr>
  </thead>
  <tbody>
    <tr><td>Nowy wydatek</td><td>Wskazanie daty wydatku</td><td>Zaproponowane</td></tr>
    <tr><td>Zaproponowane</td><td>Zapis [powiadomienia włączone]</td><td>Zaplanowane</td></tr>
    <tr><td>Zaproponowane</td><td>Zapis [powiadomienia wyłączone]</td><td>Skonfigurowane</td></tr>
    <tr><td>Zaproponowane</td><td>Wyłączenie przed zapisem</td><td>Anulowane</td></tr>
    <tr><td>Skonfigurowane</td><td>Włączenie powiadomień w Ustawieniach</td><td>Zaplanowane</td></tr>
    <tr><td>Skonfigurowane / Zaplanowane / Przeterminowane</td><td>Wybór edycji terminu</td><td>Edytowane</td></tr>
    <tr><td>Zaplanowane</td><td>Wyłączenie powiadomień w Ustawieniach</td><td>Skonfigurowane</td></tr>
    <tr><td>Zaplanowane</td><td>Nadejście daty i godziny</td><td>Wyzwolone</td></tr>
    <tr><td>Zaplanowane</td><td>Upływ terminu bez wyzwolenia</td><td>Przeterminowane</td></tr>
    <tr><td>Wyzwolone</td><td>Kolejny termin cykliczny przed <code>endDate</code></td><td>Zaplanowane</td></tr>
    <tr><td>Wyzwolone</td><td>Jednorazowe lub osiągnięcie <code>endDate</code> [po terminie]</td><td>Przeterminowane</td></tr>
    <tr><td>Zaplanowane / Przeterminowane / Edytowane</td><td>Usunięcie przypomnienia lub wydatku</td><td>Anulowane</td></tr>
    <tr><td>Edytowane</td><td>Zapis [powiadomienia włączone / wyłączone]</td><td>Zaplanowane / Skonfigurowane</td></tr>
    <tr><td>Anulowane</td><td>Zamknięcie cyklu</td><td>Koniec przypomnienia</td></tr>
  </tbody>
</table>
</div>

---

## 4. Opis techniczny systemu

Rozdział przedstawia stronę techniczną aplikacji na system Android: stos technologiczny, podział na warstwy oraz minimalne wymagania sprzętowe i systemowe. Całość działa jako natywna aplikacja na telefonie, z lokalną bazą i bez własnego serwera API (jedyne opcjonalne połączenie sieciowe obsługuje ręczne wysyłanie zgłoszeń błędów ze zrzutami ekranu przez Cloudflare Worker do GitHub Issues).

### 4.1. Zastosowane technologie

Ponieważ aplikacja obejmuje wyłącznie Androida, jako język wiodący przyjęto natywnego Kotlina, co ułatwia bezpośrednią pracę z systemowymi alarmami i plikami oraz ogranicza narzut rozwiązań wieloplatformowych. Warstwa wizualna oparta jest na Material Design 3 (tryby Systemowy, Jasny i Ciemny + ikony Material Symbols `VectorDrawable`), a skanowanie paragonów wykorzystuje wariant wbudowany (_bundled_) biblioteki ML Kit v2, niezależny od Usług Google Play. Do spinania komponentów wykorzystano lekki, ręczny kontener zależności (`AppContainer`).

| Obszar                           | Technologia                                              | Zastosowanie                                                                                                                                                                |
| -------------------------------- | -------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Język i asynchroniczność         | Kotlin, Coroutines, Flow                                 | Logika aplikacji, modele danych oraz zadania w tle wykonywane poza wątkiem interfejsu.                                                                                      |
| Interfejs użytkownika            | Jetpack Compose, Material Design 3, Navigation, Coil     | Ekrany w trybie jasnym/ciemnym/systemowym, układ adaptacyjny na tablety, wykresy, arkusze formularzy, nawigacja oraz kadrowanie i wczytywanie zdjęć pojazdów.               |
| Baza danych i preferencje        | SQLite + Room (v3), Jetpack DataStore                    | Przechowywanie pojazdów, wpisów i przypomnień (Room z weryfikacją zapytań) oraz ustawień aplikacji (DataStore: język, motyw, skala, dostępność, domyślny czas powiadomień). |
| Rozpoznawanie tekstu             | ML Kit Text Recognition v2 (bundled), FileProvider       | Odczyt ilości paliwa, ceny, kosztu i rodzaju paliwa ze zdjęcia paragonu bezpośrednio na urządzeniu.                                                                         |
| Powiadomienia w tle              | AlarmManager (`setAndAllowWhileIdle`), BroadcastReceiver | Planowanie alertów o terminach, odtwarzanie ich po restarcie telefonu oraz ostrzeżenia przebiegowe.                                                                         |
| Wymiana danych i bezpieczeństwo  | Moduł CSV, Storage Access Framework, BiometricPrompt     | Eksport i atomowy import historii wpisów w formacie CSV (41 kolumn) oraz potwierdzanie czyszczenia danych biometrią.                                                        |
| Raportowanie błędów (opcjonalne) | Cloudflare Worker → GitHub Issues                        | Wysyłanie opcjonalnych zgłoszeń z maks. 2 zrzutami ekranu z poziomu zakładki _Więcej_.                                                                                      |
| Budowanie i testy                | Android Studio, Gradle, JUnit, Robolectric 4.16          | Budowanie pakietu aplikacji oraz testy logiki obliczeniowej, bazy danych, parsera OCR i widoków Compose (na 20 rozdzielczościach).                                          |

### 4.2. Architektura systemu

Aplikacja ma architekturę opartą na wzorcu **MVVM** (_Model-View-ViewModel_), stanowiącą mobilny odpowiednik klasycznego MVC. Dzięki temu kod widoków nie miesza się z obliczeniami ani z zapisem w bazie danych, co upraszcza zmiany i testy.

Całość podzielono na cztery warstwy:

1. **Warstwa prezentacji:** ekrany w Jetpack Compose (wraz z układem adaptacyjnym `AdaptiveLayout`), kontroler stanu `AppViewModel` oraz skanowanie paragonów (`OcrHelper`, `ReceiptParser`).
2. **Warstwa logiki biznesowej:** niezależne od interfejsu moduły walidacji (`Validation`), wyliczania spalania i zasięgu (`ConsumptionCalculator`, `ConsumptionWindows`, `VehicleRangeEngine`, `RangeEstimator`, `FuelLevelEstimator`), prognozowania budżetu (`ForecastCalculator`, `AnalyticsPeriod`), cykliczności (`RecurrenceSchedule`), progów przebiegu (`OdometerReminderEvaluator`), kadrowania zdjęć (`PhotoCropMath`) oraz kodowania formatu CSV (`CsvCodec`).
3. **Warstwa danych:** repozytoria (`MotoLogRepository`, `SettingsRepository`) oraz `CsvImporter` obsługujące zapis i odczyt w bazie danych Room oraz ustawieniach DataStore.
4. **Integracja systemowa i zależności:** obsługa powiadomień po stronie Androida (`ReminderScheduler`, `ReminderReceiver`, `BootReceiver`, `Notifications`), opcjonalne zgłaszanie błędów (`BugReporter`) oraz ręczny kontener `AppContainer` przekazujący obiekty do pozostałych warstw.

Po akcji użytkownika ekran przekazuje zdarzenie do `ViewModelu`, ten sprawdza dane lub uruchamia obliczenia w warstwie logiki, a zapis w bazie zleca repozytorium w tle. Gdy dane w bazie się zmienią, strumienie `Flow` i `StateFlow` same odświeżają widoki. Przy wydatkach z terminem moduł powiadomień dodatkowo planuje alarm systemowy i odtwarza go po restarcie telefonu.

### 4.3. Wymagania sprzętowe i środowiskowe

- **System operacyjny:** Android 12.0 (API 31) lub nowszy.
- **Minimalne wymagania sprzętowe:**
  - procesor 64-bitowy ARM64,
  - minimum 3 GB RAM (zalecane 4 GB RAM dla sprawnego działania modułu OCR),
  - minimum 100 MB wolnej pamięci wewnętrznej (wystarcza na samą aplikację z wbudowanym modelem OCR, profile pojazdów ze zdjęciami, bazę wpisów oraz kopie CSV),
  - ekran dotykowy o szerokości co najmniej `320 dp` (ekrany węższe są blokowane komunikatem),
  - opcjonalny tylny aparat min. 8 Mpx z autofokusem (wymagany tylko do skanowania paragonów).
- **Zależności systemowe i uprawnienia:**
  - brak wymogu Usług Google Play dla działania OCR (`bundled`),
  - obsługa _Storage Access Framework_ przy eksporcie i imporcie CSV oraz systemowego _Photo Picker_ przy wyborze zdjęć pojazdów i zrzutów ekranu (bez dostępu do całej pamięci telefonu),
  - dostęp do aparatu przez systemowy intent `TakePicture` i _FileProvider_ wyłącznie podczas skanowania paragonu (z obsługą `ActivityNotFoundException`),
  - wyłączony backup systemowy (`android:allowBackup="false"` oraz reguły wykluczeń w `backup_rules.xml` / `data_extraction_rules.xml`).

| Uprawnienie                                 | Rodzaj / kiedy pytane                                                                                       | Po co jest potrzebne                                                                                                                                              |
| ------------------------------------------- | ----------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `android.permission.POST_NOTIFICATIONS`     | W czasie działania (Android 13+ / API 33+), dopiero przy włączaniu powiadomień lub ustawianiu przypomnienia | Wyświetlanie lokalnych przypomnień czasowych i alertów przebiegowych (`<= 1000 km`).                                                                              |
| `android.permission.RECEIVE_BOOT_COMPLETED` | Automatyczne (przy instalacji)                                                                              | Odtworzenie zaplanowanych alarmów przez `BootReceiver` po restarcie telefonu.                                                                                     |
| `android.permission.INTERNET`               | Automatyczne (przy instalacji)                                                                              | Wyłącznie pod opcjonalne, ręczne wysłanie formularza _Więcej → Zgłoś problem_ (z maks. 2 zrzutami) przez Cloudflare Worker.                                       |
| `android.permission.USE_BIOMETRIC`          | Automatyczne (dołączane przez `androidx.biometric:biometric:1.1.0`)                                         | Potwierdzenie tożsamości przez `BiometricPrompt` (odcisk palca / biometria silna lub PIN/wzór/hasło urządzenia) przed operacją _Ustawienia → Usuń wszelkie dane_. |

**Uprawnienia, których aplikacja celowo nie wymaga:** `CAMERA` (aparat otwierany systemowym `TakePicture`), `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (używa SAF i Photo Pickera), `SCHEDULE_EXACT_ALARM` (używa `AlarmManager.setAndAllowWhileIdle()`), oraz uprawnienia lokalizacji (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`).

---

## 5. Struktura danych i modeli

Dane aplikacji zapisywane są w relacyjnej bazie SQLite obsługiwanej przez bibliotekę Room (wersja schematu **3**, z migracjami `MIGRATION_1_2` oraz `MIGRATION_2_3`). Plik `motolog.db` trafia do prywatnego katalogu aplikacji na telefonie, dzięki czemu historia pojazdu pozostaje dostępna bez internetu i zachowuje spójność powiązań między wpisami.

### 5.1. Model danych

Baza danych składa się z **11 tabel** podzielonych na trzy obszary tematyczne (pełny schemat DBML znajduje się w pliku **[README/dbdiagram.txt](README/dbdiagram.txt)**):

**Pojazdy i historia wpisów**

- `vehicle` — profile pojazdów: marka, model, unikalny numer rejestracyjny, rocznik, przebieg początkowy, opcjonalne zdjęcie oraz znaczniki czasu;
- `power_source` — źródła zasilania przypisane do auta: rodzaj napędu (unikalny w ramach pojazdu), pojemność zbiornika lub baterii i referencyjne zużycie;
- `entry` — wspólna tabela bazowa historii: powiązanie z pojazdem, typ wpisu, data, opcjonalny stan licznika, koszt całkowity (w groszach), notatka oraz znaczniki czasu;
- `refueling` — szczegóły tankowań i ładowań: wybrane źródło zasilania, ilość paliwa lub energii, cena jednostkowa (w groszach), flaga tankowania do pełna oraz oznaczenie pominiętego wcześniejszego tankowania.

**Wydatki eksploatacyjne i ich podtypy**

- `expense` — część wspólna każdego wydatku: kategoria oraz nazwa lub tytuł kosztu;
- `policy` — polisy ubezpieczeniowe: ubezpieczyciel, numer polisy, data ważności i flaga polisy corocznej;
- `inspection` — badania techniczne: nazwa stacji kontroli pojazdów oraz termin kolejnego przeglądu;
- `service` — naprawy i serwisy: podkategoria (jedna z dziesięciu), warsztat, opcjonalny podział na koszt części i robocizny oraz data i przebieg następnego serwisu;
- `leasing` — raty i zobowiązania: numer bieżącej raty, łączna liczba rat, termin kolejnej płatności, cykliczność oraz pola migracji v3 (`intervalMonths`, `endDate`, `intervalUnit`);
- `other_expense` — wydatki niestandardowe: planowany kolejny termin, cykliczność oraz pola migracji v3 (`intervalMonths`, `endDate`, `intervalUnit`).

**Przypomnienia**

- `reminder` — powiadomienia powiązane z wydatkami: treść przypomnienia, data oraz godzina wyzwolenia.

#### Diagram związków encji (ERD)

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/PUM_diagram.png" alt="Diagram związków encji (ERD)" width="880"></p>

<p align="center"><em>Diagram związków encji (ERD) — wersja PUM (opracowanie własne).</em></p>

#### Specyfikacja kluczy i opis relacji

Cztery główne tabele (`vehicle`, `power_source`, `entry` oraz `reminder`) mają własny klucz główny `id` (AUTOINCREMENT). Pozostałe tabele szczegółowe (`refueling`, `expense` i pięć podtypów wydatków) korzystają z kolumny `entryId` będącej jednocześnie kluczem głównym i obcym, co wymusza relację jeden-do-jednego.

Relacje między tabelami definiują klucze obce:

- `vehicle(id)` → `power_source(vehicleId)` — relacja 1:N (maksymalnie dwa różne źródła zasilania na pojazd);
- `vehicle(id)` → `entry(vehicleId)` — relacja 1:N (historia wpisów przypisana do pojazdu);
- `entry(id)` → `refueling(entryId)` oraz `entry(id)` → `expense(entryId)` — relacje 1:1 (każdy wpis ma dokładnie jeden rekord szczegółowy);
- `power_source(id)` → `refueling(sourceId)` — relacja 1:N (reguła `ON DELETE RESTRICT` blokuje usunięcie źródła, które ma historię tankowań);
- `expense(entryId)` → `policy`, `inspection`, `service`, `leasing` oraz `other_expense` — relacja 1:1 przez `entryId` z wybranym podtypem wydatku;
- `expense(entryId)` → `reminder(entryId)` — relacja 1:N (jeden wydatek może mieć wiele przypomnień).

Dla wszystkich pozostałych relacji ustawiono usuwanie kaskadowe (`ON DELETE CASCADE`), dzięki czemu usunięcie pojazdu lub wpisu automatycznie kasuje powiązane z nim rekordy szczegółowe i przypomnienia.

#### Normalizacja danych

Schemat spełnia trzecią postać normalną (**3NF**), co zapobiega powielaniu danych i ułatwia ich edycję:

1. **1NF** — każda komórka zawiera pojedynczą wartość, a tabele mają jednoznaczne klucze główne; dlatego źródła zasilania wydzielono do osobnej tabeli `power_source` zamiast zapisywać je razem w `vehicle`.
2. **2NF** — wszystkie kolumny zależą od całego klucza głównego; każda tabela ma jednokolumnowy klucz (`id` lub `entryId`), więc nie występują zależności częściowe.
3. **3NF** — brak zależności przechodnich między kolumnami niekluczowymi; podtypy wydatków rozbito na osobne tabele 1:1 bez pustych pól, a wartości wyliczane (średnie spalanie, zasięg, prognozy) powstają na bieżąco w aplikacji zamiast zajmować miejsce w bazie.

### 5.2. Diagram klas UML

Diagram klas UML przedstawia strukturę obiektową aplikacji w podziale na warstwę prezentacji, logikę biznesową, warstwę danych, integrację systemową oraz model domenowy z typami wyliczeniowymi. Dla zachowania czytelności diagram skupia się na głównych klasach, obiektach i enumeracjach, pomijając pomocnicze typy wyników i konwerterów (`RangeSummary`, `FuelLevelEstimate`, `VehicleRangeSnapshot`, `ParsedReceipt`, `SourceRange`, `WindowStats`, `OdometerReminderAlert`, `EntryWithDetails`, `Converters`, `Mappers`, `DateUtils`).

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Classdiagram2.png" alt="Diagram klas UML aplikacji MotoLog" width="720"></p>

<p align="center"><em>Diagram klas UML aplikacji MotoLog (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

#### Szczegółowy opis klas, obiektów i enumeracji

Elementy na diagramie pogrupowano według czterech warstw aplikacji oraz modelu domenowego:

**Warstwa prezentacji i usług UI (niebieski)**

1. **Klasa `AppViewModel`:** kontroler stanu (`AndroidViewModel`), który wystawia strumienie `StateFlow` (lista pojazdów, aktywny pojazd, wpisy, przypomnienia, ustawienia) i obsługuje akcje użytkownika z ekranów Compose.
2. **Obiekty `OcrHelper` i `ReceiptParser`:** wywoływane przez ekran `FuelFormScreen`. `OcrHelper` rozpoznaje tekst z paragonu przez ML Kit i składa wiersze (`reconstructLines`), a `ReceiptParser` wyciąga ilość, cenę, kwotę oraz rodzaj paliwa (`parseAll`).
3. **Obiekt `BugReporter`:** wywoływany przez okno `BugReportDialog`. Wysyła opcjonalne zgłoszenia błędów (opis i maksymalnie 2 zrzuty ekranu) przez Cloudflare Worker do GitHub Issues.

**Warstwa logiki biznesowej (żółty)**

4. **Obiekt `Validation`:** zawiera pomocnicze reguły walidacji pojazdu i źródeł zasilania (minimum 1, maksymalnie 2 źródła).
5. **Obiekty `ConsumptionCalculator` i `ConsumptionWindows`:** wyliczają średnie spalanie między pełnymi tankowaniami osobno dla każdego źródła zasilania w oknach _Ostatnie_, _Ostatnie 3_ i _Wszystko_ (`compute`, `consumptionByEntry`, `intervals`).
6. **Obiekty `VehicleRangeEngine`, `RangeEstimator` i `FuelLevelEstimator`:** realizują dwufazowy bilans zasięgu (`SINGLE`, `PHEV`, `LPG_HYBRID`, `GENERIC_MULTI`) i szacują bieżący poziom paliwa z tempa jazdy (`evaluate`, `estimate`).
7. **Obiekty `ForecastCalculator`, `AnalyticsPeriod` i `RecurrenceSchedule`:** obliczają prognozy miesięcznych kosztów, przedziały czasowe analiz oraz kolejne terminy cykliczne (`WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM` z datą `endDate`).
8. **Obiekty `OdometerReminderEvaluator`, `PhotoCropMath` i `CsvCodec`:** oceniają alerty serwisowe (`ODOMETER_LEAD_KM = 1000L`, `DAYS_THRESHOLD = 30L`), przeliczają kadrowanie zdjęcia 1:1 oraz kodują i dekodują 41 kolumn CSV (`export`, `parse`).

**Warstwa danych i kontener zależności (fioletowy)**

9. **Klasa `AppContainer`:** lekki kontener DI tworzony przy starcie w `MotoLogApp`, udostępniający `MotoLogDatabase`, `MotoLogRepository` oraz `SettingsRepository`.
10. **Klasa `MotoLogRepository`:** przechowuje referencję do `MotoLogDatabase` (11 DAO Room), mapuje encje na modele domenowe i prowadzi transakcje zapisu (`saveRefueling`, `saveExpense`), usuwania oraz przesuwania przypomnień cyklicznych (`syncRecurringReminders`, `advanceRecurringReminderAfterFire`).
11. **Klasa `SettingsRepository`:** zapisuje w `Jetpack DataStore` preferencje użytkownika (`activeVehicleId`, `reminderLeadDays`, `reminderHour`, `reminderMinute`, `notificationsEnabled`, `notificationPermissionAsked`, `onboardingCompleted`, `notifiedOdometerKeys`, `AppLanguage`, `ThemeMode`, `UiScale`, `AccessibilitySettings`). Zamiast starszego `SharedPreferences` użyto **Jetpack DataStore** — to oficjalny następca rekomendowany przez Google, który bezpiecznie obsługuje równoległe zapisy (Coroutines/`Flow`) i nie blokuje wątku UI. Wszystkie przechowywane wartości to proste typy atomowe i jeden mały zbiór `Set<String>` (brak JSON-ów, list czy dużych obiektów).
12. **Klasa `CsvImporter`:** korzysta z `CsvCodec` i `MotoLogRepository`, buduje podgląd pliku i wykonuje atomowy import scalający w transakcji Room (`withTransaction`).

**Integracja systemowa (pomarańczowy)**

13. **Obiekty `ReminderScheduler` i `Notifications`:** planują i anulują alarmy przez `AlarmManager.setAndAllowWhileIdle()` oraz wyświetlają powiadomienia lokalne.
14. **Odbiorniki `ReminderReceiver` i `BootReceiver` (`<<BroadcastReceiver>>`):** obsługują wyzwolenie alarmu (wraz z przesunięciem kolejnego terminu cyklicznego) oraz odtwarzają harmonogram powiadomień po restarcie telefonu.

**Model domenowy i typy wyliczeniowe (zielony)**

15. **Klasa `Vehicle`:** profil pojazdu (`id`, `make`, `model`, `plate`, `year`, `initialOdometer`, `photoPath: String?`, `sources: List<PowerSource>`).
16. **Klasa `PowerSource`:** pojedyncze źródło zasilania (`id`, `vehicleId`, `kind: FuelKind`, `capacity`, `consumption`).
17. **Klasa `Entry`:** wspólny wpis w historii (`id`, `vehicleId`, `type: EntryType`, `date`, `odometer: Long?`, `cost`, `note: String?`, `refueling: RefuelingDetail?`, `expense: ExpenseDetail?`, `reminders: List<Reminder>`).
18. **Klasa `RefuelingDetail`:** szczegóły tankowania lub ładowania (`sourceId`, `amount`, `unitPrice`, `full`, `skippedPrevious`).
19. **Klasa `Reminder`:** przypomnienie powiązane z wydatkiem (`id`, `entryId`, `name`, `date`, `time`).
20. **Klasa `ExpenseDetail` i klasy szczegółowe podtypów:** `ExpenseDetail` (`category: ExpenseCategory`, `name`) przechowuje opcjonalne obiekty dla pięciu kategorii: `PolicyInfo` (`insurer: String?`, `policyNumber: String?`, `validUntil: Long?`, `annual: Boolean`), `InspectionInfo` (`station: String?`, `nextDate: Long?`), `ServiceInfo` (`serviceCategory: ServiceCategory`, `workshop: String?`, `partsCost: Long?`, `laborCost: Long?`, `nextDate: Long?`, `nextOdometer: Long?`), `LeasingInfo` (`installmentNo: Int?`, `installmentsTotal: Int?`, `nextDate: Long?`, `recurrence: Recurrence`, `intervalMonths: Int`, `endDate: Long?`, `intervalUnit: RecurrenceUnit`) oraz `OtherInfo` (`nextDate: Long?`, `recurrence: Recurrence`, `intervalMonths: Int`, `endDate: Long?`, `intervalUnit: RecurrenceUnit`).
21. **Typy wyliczeniowe (`<<enumeration>>`):** `FuelKind` (5 wartości), `EntryType` (`REFUELING`, `EXPENSE`), `ExpenseCategory` (5 wartości), `ServiceCategory` (10 podkategorii serwisu), `Recurrence` (`NONE`, `WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM`) oraz `RecurrenceUnit` (`WEEKS`, `MONTHS`, `YEARS`).

#### Relacje i krotności na diagramie klas

- **Kompozycja w DI i kontrolerze:** `AppContainer` tworzy po jednej instancji `MotoLogDatabase`, `MotoLogRepository` oraz `SettingsRepository` (`1` do `1`); `AppViewModel` tworzy `CsvImporter` (`1` do `1`).
- **Agregacja:** `AppViewModel` korzysta z `MotoLogRepository` i `SettingsRepository` (`1` do `1`), a `CsvImporter` utrzymuje referencję do `MotoLogRepository` (`1` do `1`).
- **Kompozycja w modelu domenowym:** `Vehicle` posiada od `1` do `2` obiektów `PowerSource`; `Entry` zawiera opcjonalny `RefuelingDetail` lub `ExpenseDetail` (`0..1`) oraz listę `Reminder` (`0..*`); `ExpenseDetail` przechowuje opcjonalny obiekt szczegółów wybranej kategorii (`0..1`).
- **Asocjacja:** `MotoLogRepository` odwołuje się do wstrzykniętego `MotoLogDatabase` (`1` do `1`); `Vehicle` zbiera wpisy `Entry` (`1` do `0..*`); `RefuelingDetail` wskazuje `PowerSource` (`0..*` do `1`), a poszczególne klasy modelu wskazują odpowiednie typy wyliczeniowe (`PowerSource` → `FuelKind`, `Entry` → `EntryType`, `ExpenseDetail` → `ExpenseCategory`, `ServiceInfo` → `ServiceCategory`, a obie klasy `LeasingInfo` i `OtherInfo` → `Recurrence` oraz `RecurrenceUnit` w krotności `0..*` do `1`).
- **Zależność (`<<use>>`):** na diagramie narysowano główne zależności (`AppViewModel` → `CsvCodec`, `OdometerReminderEvaluator`, `ReminderScheduler`, `Notifications`; `CsvImporter` → `CsvCodec`; `MotoLogRepository` → `RecurrenceSchedule`; `ReminderScheduler` → `ReminderReceiver`; `ReminderReceiver` → `Notifications`; `BootReceiver` → `ReminderScheduler`). Dla czytelności pominięto długie strzałki krzyżujące warstwy: `ReminderReceiver` / `BootReceiver` → `AppContainer` (`MotoLogRepository`, `SettingsRepository`), `ReminderReceiver` → `ReminderScheduler`, `ReceiptParser` / `Validation` → `FuelKind` oraz wywołania z ekranów `FuelFormScreen` (`OcrHelper`, `ReceiptParser`) i `BugReportDialog` (`BugReporter`).

---

## 6. Projekt interfejsu użytkownika (GUI) — etap koncepcyjny

Rozdział przedstawia koncepcyjny projekt interfejsu użytkownika (oparty na Material Design 3), siedem powiązanych makiet ekranów oraz sposób nawigacji pomiędzy nimi.

### 6.1. Charakterystyka interfejsu i zasady obsługi

Głównym założeniem projektu ekranów jest ograniczenie liczby kroków potrzebnych do dodania wpisu. Z każdego miejsca dolnego paska nawigacji oraz bezpośrednio z pulpitu pojazdu można przejść do dodania nowego zdarzenia jednym dotknięciem przycisku „+ Dodaj”. Formularze grupują pola w logicznej kolejności, podpowiadają wartości domyślne i przeliczają na bieżąco cenę jednostkową paliwa na podstawie ilości oraz kosztu całkowitego.

Przy projektowaniu interfejsu przyjęto kilka stałych zasad obsługi:

- **Kontrola błędów bez utraty danych** — niespełnienie warunku (na przykład podanie przebiegu niższego od poprzedniego albo pustej kwoty) zatrzymuje zapis i wyświetla komunikat pod błędnym polem, ale zachowuje pozostałe wartości wpisane w formularzu.
- **Skaner paragonów na starcie formularza** — odczyt OCR jest dostępny przed ręczną edycją pól tankowania; po zeskanowaniu paragonu użytkownik może powtórzyć zdjęcie albo przejść do ręcznego uzupełnienia brakujących danych (najczęściej stanu licznika).
- **Przypomnienia oparte na dacie lub przebiegu** — aplikacja obsługuje terminy z wyborem godziny i minut (domyślnie `09:00`) oraz alerty przebiegowe `<= 1 000 km` przed kolejnym serwisem.
- **Potwierdzenie po zapisie** — po poprawnym zapisaniu wpisu aplikacja wraca na ekran główny, pokazuje baner z podsumowaniem dodanego zdarzenia i od razu aktualizuje zasięg oraz historię.

Aplikacja wspiera tryby motywu jasny, ciemny oraz systemowy; makiety koncepcyjne przygotowano w jasnej palecie, a obok ekranów umieszczono żółte dymki z krótkim opisem przycisków, komunikatów i zasad działania.

### 6.2. Specyfikacja widoków i makiety koncepcyjne GUI

Zestaw obejmuje siedem powiązanych ekranów realizowanych przez aktora **Użytkownik** w ramach dwóch głównych ścieżek: rejestracji tankowania (`UC05` ze skanem `UC08`, powiązane z `WF-02` i `WF-11`) oraz dodawania wydatku z przypomnieniem (`UC10`, `UC11`, powiązane z `WF-05` i `WF-06`).

> **Wstępne szkice MD3 na kartkach (telefony i tablet):** rozrysowane ręcznie ekrany i komponenty Material Design 3 znajdują się w pliku PDF:
>
> <a href="README/Zdjecia_diagramy/Dominik%20Kura%C5%9B.pdf" target="_blank"><img src="https://img.shields.io/badge/Otwórz-Dominik%20Kuraś.pdf%20(Szkice%20MD3)-BDF56F?style=for-the-badge&logo=adobeacrobatreader&logoColor=17270B" alt="Otwórz Dominik Kuraś.pdf"></a>

| Widok                    | Elementy na makiecie                                                                                                                                                               | Zachowanie i przejścia                                                                                                                                                                                                    |
| ------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **W-01** Ekran główny    | Wybór pojazdu, zielony baner potwierdzenia, karta zasięgu, kafelki kosztów i przebiegu, najbliższe przypomnienie, 3 ostatnie wpisy, przycisk „+ Dodaj” oraz dolny pasek nawigacji. | Przycisk „+ Dodaj” otwiera wybór wpisu (W-02), a przycisk „Wszystkie >” przy ostatnich wpisach oraz zakładka „Historia” na dolnym pasku przenoszą do historii (W-05). Po zapisaniu wpisu pojawia się baner potwierdzenia. |
| **W-02** Menu dodawania  | Przyciemniony pulpit, arkusz z kartami „Tankowanie” i „Wydatek”, skróty kategorii („Serwis”, „Przegląd”, „Polisa”, „Inny”), „Anuluj”.                                              | „Tankowanie” otwiera W-03, „Wydatek” lub skrót otwiera W-04, a „Anuluj” wraca do W-01.                                                                                                                                    |
| **W-03a** Skaner OCR     | Podgląd paragonu, odczytane dane (ilość, cena, koszt, data), ostrzeżenie o braku licznika, „Użyj w formularzu”, „Powtórz zdjęcie”, „Anuluj”.                                       | Uruchamiany na starcie W-03 przed edycją pól. „Powtórz zdjęcie” ponawia skan; „Użyj w formularzu” przenosi dane do W-03.                                                                                                  |
| **W-03** Tankowanie      | Data, „Skanuj paragon (OCR)”, ostrzeżenie o dacie wstecznej, źródło paliwa, przebieg, ilość, koszt, przełączniki, notatka, „Zapisz”, „Anuluj”.                                     | Poprawny zapis wraca do W-01 i aktualizuje W-05. Błędny przebieg zatrzymuje w W-03 i zachowuje wpisane pola.                                                                                                              |
| **W-04** Wydatek         | Kategoria, nazwa, kwota, data, następny termin, próg przebiegu, przypomnienie, notatka, „Dodaj wydatek”, „Anuluj”.                                                                 | Zapis dodaje koszt i przypomnienie, po czym wraca do W-01. Pusta kwota blokuje zapis i oznacza pole.                                                                                                                      |
| **W-05** Historia wpisów | Wybór pojazdu, filtry kategorii, podsumowanie kosztów, lista wpisów, dolny pasek nawigacji.                                                                                        | Filtry zawężają listę; nowy wpis pojawia się na górze. Kliknięcie pozycji otwiera jej edycję.                                                                                                                             |
| **W-06** Przypomnienia   | Karty terminów: zaległe (czerwone), bliskie (pomarańczowe) oraz przyszłe (niebieskie i szare) z datą lub progiem km.                                                               | Dotknięcie karty otwiera powiązany wydatek w W-04; dolny pasek pozwala wrócić do W-01 lub W-05.                                                                                                                           |

<div align="center">
<table>
  <tr>
    <th align="center">W-01 Ekran główny</th>
    <th align="center">W-02 Menu dodawania</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w01_ekranglowny.png" alt="W-01" width="400"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w02_menudodawania.png" alt="W-02" width="400"></td>
  </tr>
</table>
<p><em>Makiety ekranu głównego (W-01) oraz menu wyboru rodzaju wpisu (W-02) (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>
</div>

<div align="center">
<table>
  <tr>
    <th align="center">W-03a Skaner OCR</th>
    <th align="center">W-03 Tankowanie</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w03a_skanerocr.png" alt="W-03a" width="400"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w03_formularztankowania.png" alt="W-03" width="400"></td>
  </tr>
</table>
<p><em>Makiety skanera paragonów (W-03a) oraz formularza tankowania (W-03) (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>
</div>

<div align="center">
<table>
  <tr>
    <th align="center">W-04 Wydatek</th>
    <th align="center">W-05 Historia wpisów</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w04_formularzwydatku.png" alt="W-04" width="400"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w05_historiawpisow.png" alt="W-05" width="400"></td>
  </tr>
</table>
<p><em>Makiety formularza wydatku (W-04) oraz historii wpisów (W-05) (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>
</div>

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w06_listaprzypomnien.png" alt="W-06 Lista przypomnień eksploatacyjnych" width="520"></p>

<p align="center"><em>W-06: Lista przypomnień eksploatacyjnych (opracowanie własne przy użyciu Software Ideas Modeler).</em></p>

### 6.3. Nawigacja, interakcje i weryfikacja scenariuszy

Nawigacja w aplikacji opiera się na dwóch mechanizmach: stałym dolnym pasku zakładek („Start”, „Historia”, „Analizy”, „Więcej”) do przeglądania danych oraz przycisku „+ Dodaj”, który uruchamia ścieżkę wprowadzania nowego wpisu. Po dotknięciu „+ Dodaj” na ekranie W-01 wysuwa się arkusz W-02, z którego użytkownik przechodzi do tankowania (`W-01 → W-02 → W-03 ↔ W-03a → W-01`) albo wydatku (`W-01 → W-02 → W-04 → W-01`). W każdym formularzu przycisk „Anuluj” lub ikona zamknięcia przerywa operację i wraca do pulpitu bez zapisywania zmian.

Wybrane funkcje realizuje się z poziomu interfejsu w następujący sposób:

- **Rejestracja tankowania ze skanem paragonu** — na samym starcie formularza W-03, przed ręczną edycją pól, użytkownik może uruchomić skaner W-03a, w razie potrzeby powtórzyć zdjęcie, a po przeniesieniu odczytanej kwoty i ilości paliwa dopisać brakujący stan licznika i zatwierdzić formularz przyciskiem „Zapisz tankowanie”. System przelicza cenę za litr, aktualizuje szacowany zasięg i wraca na W-01.
- **Rejestracja wydatku z przypomnieniem** — po wyborze kategorii w W-02 otwiera się formularz W-04. Wpisanie przyszłego terminu automatycznie podpowiada przypomnienie na 7 dni przed datą zdarzenia (opcjonalnie uzupełnione o próg przebiegu). Po zapisie koszt trafia do historii W-05, a termin pojawia się na liście W-06.
- **Przeglądanie i filtrowanie danych** — na ekranie W-05 przyciski kategorii od razu filtrują listę wpisów, a na ekranie W-06 kolory kart wyraźnie odróżniają sprawy pilne od odległych terminów.

| Sprawdzenie                                                                                        | Oczekiwany wynik na makiecie                                                                                                                             |
| -------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Użytkownik przechodzi z W-01 przez „+ Dodaj” do W-03, wpisuje poprawne dane i zapisuje tankowanie. | Na W-01 pojawia się baner potwierdzenia i nowy wpis, a pozycja trafia też na górę historii w W-05.                                                       |
| Na początku W-03 użytkownik skanuje paragon (OCR), ale zdjęcie nie zawiera stanu licznika.         | Widok W-03a wyświetla odczytane pola z ostrzeżeniem o braku licznika, a „Użyj w formularzu” przenosi dane do W-03, gdzie można dopisać przebieg ręcznie. |
| W formularzu W-03 podano przebieg niższy od poprzedniego przy próbie zapisu.                       | Formularz pozostaje w W-03, podświetla pole przebiegu na czerwono i zachowuje wpisane ilość, koszt oraz notatkę.                                         |
| W formularzu W-04 pozostawiono puste pole kwoty i wybrano zapis wydatku.                           | Zapis zostaje zablokowany w W-04, a pod pustym polem kwoty wyświetla się komunikat błędu.                                                                |
| Użytkownik uzupełnia w W-04 przyszłą datę kolejnego serwisu oraz próg przebiegu.                   | W-04 domyślnie podpowiada przypomnienie na 7 dni przed terminem, a po zapisie widać je na liście W-06.                                                   |
| W W-03 albo W-04 użytkownik wybiera „Anuluj”.                                                      | Aplikacja wraca do W-01 bez zapisywania wpisu i bez zmian w podsumowaniach.                                                                              |

---

## 7. Implementacja wybranych mechanizmów aplikacji

Poniżej opisano główne moduły domenowe i systemowe aplikacji:

### 7.1. Silnik zasięgu i spalania

- **`ConsumptionCalculator` i `ConsumptionWindows`:** średnie spalanie liczone jest wyłącznie między pełnymi tankowaniami, osobno dla każdego źródła zasilania w pojeździe, jako średnia ważona dystansem w trzech oknach czasowych: _Ostatnie_, _Ostatnie 3_ oraz _Wszystko_. Flaga pominięcia poprzedniego tankowania przerywa stary cykl i zaczyna nowy pomiar bez psucia statystyk.
- **`VehicleRangeEngine` i `FuelLevelEstimator`:** dwufazowy bilans energetyczny dla trybów `SINGLE`, `PHEV`, `LPG_HYBRID` i `GENERIC_MULTI`. W hybrydzie plug-in najpierw rozładowywana jest bateria (czyste cykle EV i paliwowe liczone są osobno; przy samej historii ładowań spalanie benzyny pozostaje nieokreślone), a przy LPG + benzynie w pierwszej fazie uwzględniana jest realna pojemność butli (~80% lub największe pełne tankowanie) wraz z benzyną rozruchową, a po wyczerpaniu gazu przejście na samą benzynę. Na ekranie _Start_ poziom paliwa szacowany jest na bieżąco z dziennego tempa jazdy (okno 180 dni).

### 7.2. Cykliczność wydatków i hybrydowe powiadomienia

- **`RecurrenceSchedule`:** obsługa powtarzania `WEEKLY`, `MONTHLY`, `YEARLY` oraz `CUSTOM` (wybór co ile `tygodni`, `miesięcy` lub `lat` + opcjonalna data końcowa `endDate`). Po wywołaniu przypomnienia cyklicznego `ReminderReceiver` automatycznie wyznacza i planuje kolejny termin aż do daty końcowej lub ostatniej raty.
- **`ReminderScheduler`, `BootReceiver` i `OdometerReminderEvaluator`:** alarmy czasowe planowane przez `AlarmManager.setAndAllowWhileIdle()` i odtwarzane po restarcie telefonu. Równolegle aplikacja kontroluje progi przebiegu z `ServiceInfo.nextOdometer` i wyzwala alerty oraz ostrzeżenia na ekranie _Start_ / _Przypomnienia_, gdy do kolejnego serwisu zostanie `<= 1000 km` lub termin został przekroczony.

### 7.3. Skanowanie paragonów OCR (offline)

- **`OcrHelper` i `ReceiptParser`:** wbudowany (_bundled_) ML Kit Text Recognition v2 uruchamiany z aparatu przez `TakePicture` i `FileProvider` (z usuwaniem plików tymczasowych po skanie). Geometryczna rekonstrukcja wierszy po współrzędnych Y/X łączy lewą i prawą kolumnę paragonu, odfiltrowuje linie podatkowe/sklepowe (VAT, PTU, Reszta, Gotówka, kawa, hot-dog, płyn), poprawia typowe błędy OCR i obsługuje wiele paliw na jednym paragonie (przy aucie dwupaliwowym otwiera okno wyboru w MD3).

### 7.4. Bezstratny eksport i atomowy import CSV

- **`CsvCodec` i `CsvImporter`:** format UTF-8 z separatorem `;`, datami jako `epochDay`, kwotami w groszach oraz listą przypomnień (`nazwa~epochDay~HH:mm`) w **41 kolumnach**. Import najpierw buduje podgląd (liczba aut i wpisów), a następnie wykonuje atomowy zapis scalający w jednej transakcji Room (`withTransaction`).

### 7.5. Kadrowanie zdjęć 1:1 i opcjonalne zgłaszanie błędów

- **`PhotoCropMath` i `VehiclePhotoCropDialog`:** pełnoekranowy kadrownik 1:1 w MD3 obsługiwany gestami pan i pinch-to-zoom, z przyciemnionym tłem (_scrim_) poza kadrem i siatką trójpodziału. Zapisuje gotowy obraz JPEG `1024×1024` w `files/vehicles/` i uruchamia się przy wyborze nowego zdjęcia. W trybie Dostępności dostępne są również przyciski krokowe.
- **`BugReporter` i `BugReportDialog`:** opcjonalne zgłoszenie błędu w zakładce _Więcej_ (opis + do 2 zrzutów z galerii) wysyłane przez Cloudflare Worker do GitHub Issues z uwierzytelnianiem po stronie Workera.

---

## 8. Prezentacja warstwy użytkowej aplikacji

Interfejs aplikacji opiera się na **Material Design 3** (tryby **Systemowy / Jasny / Ciemny**), wektorach Material Symbols (`VectorDrawable`), dynamicznej zmianie języka **Polski / English** bez restartu, skalowaniu interfejsu (**88% / 100% / 115%**), trybie **Dostępności** oraz układzie adaptacyjnym na tablety (`>= 600 dp` z bocznym `NavigationRail` i widokiem **Master–Detail**; minimalna obsługiwana szerokość `320 dp`).

Główne widoki i scenariusze użytkownika:

- **Instruktaż („Instruktor”) i Pusty garaż (`TutorialOverlay`, `EmptyGarageScreen`):** wbudowany **12-krokowy przewodnik z podświetleniem (spotlight)**, który sam przełącza zakładki i zaznacza właściwy element na ekranie. Działa przy pierwszym uruchomieniu oraz na życzenie z _Więcej_ lub _Ustawień_. Gdy nie ma jeszcze zapisanego pojazdu, aplikacja pokazuje prosty ekran pustego garażu z wyborem _Dodaj pojazd_ albo _Importuj historię (CSV)_.
- **Start (`HomeScreen`):** selektor pojazdu z góry, duża klikalna karta zasięgu z kołowym wskaźnikiem `%`, kafelki wydatków miesiąca i przebiegu, warunkowy pasek _Najbliższy termin_ (`<= 30 dni` lub `<= 1000 km`) oraz ostatnie wpisy (5 na telefonie / 10 na tablecie) z wyliczonym spalaniem.
- **Dodawanie/edycja pojazdu i kadrowanie zdjęcia 1:1 (`VehicleFormScreen`, `VehiclePhotoCropDialog`):** podgląd wybranego zdjęcia, pełnoekranowy kadrownik 1:1 w MD3 obsługiwany gestami przesuwania i przybliżania przy wyborze nowego zdjęcia (z przyciemnionym _scrimem_ poza kadrem i siatką trójpodziału), walidacja unikalnego numeru rejestracyjnego oraz 1 lub 2 źródeł zasilania.
- **Dodawanie tankowania i OCR (`FuelFormScreen`):** skaner paragonu na starcie formularza, wybór źródła, live-przeliczanie trzeciej wartości z dowolnych dwóch, zablokowane pole _Średnie spalanie_ liczone na żywo.
- **Dodawanie wydatku i przypomnień (`ExpenseFormScreen`):** 5 kategorii, własna cykliczność, chipy szybkich przypomnień, auto-scroll przy dodawaniu własnego terminu i wybór godziny w MD3.
- **Historia (`HistoryScreen`):** 7 kategorii filtrów (w tym `Leasing` i `Inne`), przycisk `Filtry` otwierający minimalistyczny arkusz z 4 trybami sortowania i wyborem zakresu dat (`MotoLogDateRangeDialog` z jednowierszowym nagłówkiem `Od - Do`), przełącznik `Wszystkie pojazdy` przeniesiony do odświeżonego selektora u góry z etykietami aut na wpisach, podsumowanie aktywnych filtrów w karcie `WIDOCZNE WPISY`, doczytywanie po 30 pozycji oraz układ Master-Detail na tablecie. Po kliknięciu `Filtry` rozwinięty selektor najpierw się zwija.
- **Analizy (`AnalyticsScreen`, `AnalyticsMonthDetailSheet`):** przełącznik pojazd / wszystkie pojazdy, karta bieżącego miesiąca, prognoza kolejnego miesiąca, wykresy kosztów (3/6/12/Własny) i spalania per źródło, kategorie i porównanie aut. Kliknięcie słupka miesiąca lub dnia otwiera adaptacyjne okno szczegółów (arkusz ~88% wysokości na telefonie, wyśrodkowany dialog na tablecie) z podziałem na paliwo, pojazdy i kategorie oraz bezpośrednim przejściem do Historii posortowanej od najdroższych (`COST_DESC`).
- **Kalkulator zasięgu (`CalculatorScreen`):** dwufazowy kokpit, okna spalania, przyciski `±10/50/100 km` z blokadą zejścia poniżej ostatniego przebiegu, ręczne nadpisanie spalania i planer trasy.
- **Więcej, Ustawienia i uprawnienia (`MoreScreen`, `SettingsScreen`, `RemindersScreen`, `PermissionCheckDialog`):** lista wszystkich przypomnień i alertów przebiegowych, eksport/import CSV, _Zgłoś problem_, _Polityka prywatności_, wybór języka/motywu/skali/dostępności oraz czyszczenie wszystkich danych za potwierdzeniem biometrycznym. Dodatkowo aplikacja raz na 30 dni lub 300 uruchomień sprawdza, czy brakuje zgody na powiadomienia (`POST_NOTIFICATIONS`), i pozwala przejść prosto do ustawień systemowych albo wyłączyć ten komunikat na stałe (*Nie pokazuj więcej*).

### 8.1. Instruktaż krok po kroku (12 ekranów)

Instruktaż działa bezpośrednio na prawdziwych ekranach aplikacji. Przyciemnia resztę widoku, wycina podświetloną ramkę wokół konkretnego przycisku albo karty i sam przenosi użytkownika na odpowiednią zakładkę.

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">1. Ustawienia na start</th>
    <th align="center" width="25%">2. Wybór pojazdu</th>
    <th align="center" width="25%">3. Zasięg na głównej</th>
    <th align="center" width="25%">4. Wydatki i przebieg</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/1.jpg" alt="Krok 1: Ustawienia na start" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/2.jpg" alt="Krok 2: Wybór pojazdu" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/3.jpg" alt="Krok 3: Zasięg na głównej" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/4.jpg" alt="Krok 4: Wydatki i przebieg" width="180"></td>
  </tr>
  <tr>
    <td align="center">Na samym początku wybierasz język aplikacji i motyw (systemowy, jasny albo ciemny).</td>
    <td align="center">Górny pasek przełącza pojazdy (a w Historii także na cały garaż), dodaje nowe profile i edytuje obecny.</td>
    <td align="center">Karta zasięgu pokazuje szacowane kilometry i poziom paliwa. Dolicza też dni, które minęły od ostatniego wpisu.</td>
    <td align="center">Pod zasięgiem masz koszty z bieżącego miesiąca, ostatni stan licznika i najbliższe przypomnienie.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">5. Dodaj wpis</th>
    <th align="center" width="25%">6. Historia</th>
    <th align="center" width="25%">7. Filtry w historii</th>
    <th align="center" width="25%">8. Kalkulator zasięgu</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/5.jpg" alt="Krok 5: Dodaj wpis" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/6.jpg" alt="Krok 6: Historia" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/7.jpg" alt="Krok 7: Filtry w historii" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/8.jpg" alt="Krok 8: Kalkulator zasięgu" width="180"></td>
  </tr>
  <tr>
    <td align="center">Przycisk plusa otwiera szybkie dodawanie tankowania (także ze skanu paragonu OCR) lub wydatku.</td>
    <td align="center">Tu trafiają wszystkie tankowania i wydatki. Kliknięcie pozycji otwiera jej edycję albo usuwanie.</td>
    <td align="center">Filtrujesz po kategoriach, a pod przyciskiem Filtry ustawiasz sortowanie i zakres dat.</td>
    <td align="center">Kalkulator liczy zasięg dokładnie dla wpisanego przebiegu.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">9. Analizy</th>
    <th align="center" width="25%">10. Przypomnienia</th>
    <th align="center" width="25%">11. Więcej</th>
    <th align="center" width="25%">12. Ustawienia</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/9.jpg" alt="Krok 9: Analizy" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/10.jpg" alt="Krok 10: Przypomnienia" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/11.jpg" alt="Krok 11: Więcej" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/12.jpg" alt="Krok 12: Ustawienia" width="180"></td>
  </tr>
  <tr>
    <td align="center">Podsumowanie miesiąca, wykresy kosztów (klikalne słupki ze szczegółami) i spalania, porównanie aut oraz prognoza.</td>
    <td align="center">Alerty pojawiają się w wybranym dniu albo wtedy, gdy do kolejnego serwisu zostanie mniej niż 1 000 km.</td>
    <td align="center">Szybkie przejście do przypomnień, eksportu i importu CSV, instruktażu oraz ustawień.</td>
    <td align="center">Konfiguracja języka, motywu, skali interfejsu, dostępności, biometrii i zgłaszania błędów.</td>
  </tr>
</table>
</div>

### 8.2. Najważniejsze ekrany (telefon)

Pełny zestaw zrzutów leży w katalogach [Zdjecia_telefon/](README/Zdjecia_diagramy/Zdjecia_telefon/) i [Zdjecia_tablet/](README/Zdjecia_diagramy/Zdjecia_tablet/). Poniżej 16 najważniejszych widoków z telefonu, ułożonych po kolei tak, jak korzysta się z aplikacji.

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Pusty garaż</th>
    <th align="center" width="25%">Start (Skoda LPG)</th>
    <th align="center" width="25%">Selektor pojazdu</th>
    <th align="center" width="25%">Kadrowanie zdjęcia 1:1</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/02_pusty_garaz.jpg" alt="Pusty garaż" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/05_start_glowny_skoda_lpg.jpg" alt="Start Skoda LPG" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/06_selektor_pojazdu_rozwiniety.jpg" alt="Selektor pojazdu" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/08_pojazd_kadrowanie_zdjecia_1x1.jpg" alt="Kadrownik 1:1" width="180"></td>
  </tr>
  <tr>
    <td align="center">Ekran startowy, gdy nie ma jeszcze żadnego auta: dodanie ręczne albo import CSV.</td>
    <td align="center">Klikalna karta zasięgu, wydatki miesiąca, przebieg i ostatnie wpisy ze spalaniem.</td>
    <td align="center">Lista aut rozwija się bezpośrednio pod paskiem, z edycją i dodawaniem profilu.</td>
    <td align="center">Przesuwanie i zoomowanie palcami. Poza kadrem widać przyciemnioną resztę zdjęcia.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Co chcesz dodać?</th>
    <th align="center" width="25%">Skan paragonu (Shell)</th>
    <th align="center" width="25%">Tankowanie po OCR</th>
    <th align="center" width="25%">Wydatek (Polisa)</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/13_dodaj_arkusz_wyboru.jpg" alt="Arkusz dodawania" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/16_tankowanie_skanowanie_paragonu_ocr.jpg" alt="Skanowanie paragonu Shell" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/18_tankowanie_po_ocr_z_spalaniem.jpg" alt="Tankowanie po OCR" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/21_wydatek_polisa.jpg" alt="Wydatek Polisa" width="180"></td>
  </tr>
  <tr>
    <td align="center">Dwie opcje po kliknięciu plusa: Tankowanie albo Wydatek.</td>
    <td align="center">Prawdziwy paragon z zakupami sklepowymi i podsumowaniem PTU.</td>
    <td align="center">OCR odfiltrował sklep i podatek, a po wpisaniu licznika wyliczył spalanie 3,9 l/100 km.</td>
    <td align="center">Ważność ustawia się na rok minus dzień. Chipy biorą dni i godzinę z Ustawień.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Historia</th>
    <th align="center" width="25%">Kalkulator (Faza 1)</th>
    <th align="center" width="25%">Kalkulator (+100 km)</th>
    <th align="center" width="25%">Planer trasy</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/23_historia_wszystkie.jpg" alt="Historia" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/26_kalkulator_okno_ostatnie.jpg" alt="Kalkulator Faza 1" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/30_kalkulator_symulacja_plus_100km.jpg" alt="Kalkulator plus 100 km" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/33_kalkulator_planer_wynik.jpg" alt="Planer trasy" width="180"></td>
  </tr>
  <tr>
    <td align="center">Filtry kategorii, podsumowanie kosztów i doczytywanie co 30 wpisów.</td>
    <td align="center">LPG schodzi razem z benzyną rozruchową (332 km, 34%).</td>
    <td align="center">Po symulacji +100 km gaz się kończy i kalkulator przechodzi na benzynę (184 km).</td>
    <td align="center">Koszt wyjazdu liczony ze spalania i ceny podstawionych z auta (87,14 zł za 300 km).</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Analizy (LPG)</th>
    <th align="center" width="25%">Przypomnienia</th>
    <th align="center" width="25%">Więcej (PL)</th>
    <th align="center" width="25%">Ustawienia i Dostępność</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/35_analizy_koszty_i_spalanie_lpg.jpg" alt="Analizy LPG" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/42_przypomnienia_przebieg_i_data.jpg" alt="Przypomnienia" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/43_wiecej_pl.jpg" alt="Więcej PL" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/57_ustawienia_dostepnosc_wlaczona.jpg" alt="Ustawienia i Dostępność" width="180"></td>
  </tr>
  <tr>
    <td align="center">Koszty w czasie i średnie spalanie liczone osobno dla wybranego paliwa.</td>
    <td align="center">Osobna sekcja na alerty po przebiegu (<= 1 000 km) i po dacie z godziną.</td>
    <td align="center">Eksport/import CSV, instruktaż, zgłoszenie błędu i polityka prywatności.</td>
    <td align="center">6 opcji dostępności, w tym wysoki kontrast, pogrubienie i pola 56 dp.</td>
  </tr>
</table>
</div>

Poniżej nowsze ujęcia pokazujące przebudowaną zakładkę Historia, wspólny kalendarz MD3, klikalne szczegóły miesiąca w Analizach oraz systemowe ustawienia powiadomień.

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Nowy selektor pojazdu</th>
    <th align="center" width="25%">Filtry historii</th>
    <th align="center" width="25%">Własny zakres dat</th>
    <th align="center" width="25%">Cały garaż z filtrami</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/59_historia_selektor_pojazdu_wszystkie.jpg" alt="Nowy selektor pojazdu MD3" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/60_historia_filtry_arkusz.jpg" alt="Arkusz filtrów historii" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/62_historia_filtry_wlasny_zakres.jpg" alt="Filtry historii z własnym zakresem dat" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/63_historia_wszystkie_pojazdy_filtry_aktywne.jpg" alt="Historia dla wszystkich pojazdów z filtrami" width="180"></td>
  </tr>
  <tr>
    <td align="center">Wyróżniona opcja wszystkich pojazdów (4 w garażu) i zaokrąglony, odseparowany panel.</td>
    <td align="center">Sortowanie i zakres dat bez duplikowania wyboru pojazdów z górnego selektora.</td>
    <td align="center">Po wybraniu własnego okresu widać wybrany przedział bezpośrednio przed zastosowaniem.</td>
    <td align="center">Aktywne filtry i daty w karcie podsumowania oraz etykiety konkretnych aut przy wpisach.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="33%">Kalendarz zakresu dat MD3</th>
    <th align="center" width="33%">Szczegóły miesiąca (Analizy)</th>
    <th align="center" width="33%">Uprawnienia powiadomień</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/61_kalendarz_zakres_dat_md3.jpg" alt="Kalendarz zakresu dat MD3" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/64_analizy_szczegoly_miesiaca_arkusz.jpg" alt="Arkusz szczegółów miesiąca w Analizach" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/65_android_powiadomienia_systemowe_wlaczone.jpg" alt="Systemowe ustawienia powiadomień Android" width="180"></td>
  </tr>
  <tr>
    <td align="center">Wspólny dialog z jednowierszowym nagłówkiem `Od - Do` używany w Historii i Analizach.</td>
    <td align="center">Arkusz po kliknięciu słupka miesiąca: spalanie, kategorie i skok do Historii od najdroższych.</td>
    <td align="center">Ekran systemowy Androida, do którego kieruje okresowe przypomnienie o uprawnieniach.</td>
  </tr>
</table>
</div>

### 8.3. Telefon vs Tablet (układ adaptacyjny MD3)

Od szerokości `600 dp` dolny pasek zamienia się w boczny `NavigationRail`, a w poziomie (`Expanded`) ekrany dzielą się na dwie kolumny. W Historii i Więcej kliknięcie pozycji od razu otwiera podgląd obok listy.

<div align="center">
<table>
  <tr>
    <th align="center">Ekran</th>
    <th align="center">Telefon (1 kolumna)</th>
    <th align="center">Tablet poziom (2 kolumny / Master–Detail)</th>
  </tr>
  <tr>
    <td align="center"><strong>Start</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/05_start_glowny_skoda_lpg.jpg" alt="Start telefon" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/01_tablet_poziom_start_selektor_pojazdow.jpg" alt="Start tablet poziom" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>Historia</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/23_historia_wszystkie.jpg" alt="Historia telefon" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/03_tablet_poziom_historia_master_detail.jpg" alt="Historia tablet Master-Detail" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>Analizy</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/35_analizy_koszty_i_spalanie_lpg.jpg" alt="Analizy telefon" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/05_tablet_poziom_analizy_pojazd.jpg" alt="Analizy tablet poziom" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>Szczegóły miesiąca</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/64_analizy_szczegoly_miesiaca_arkusz.jpg" alt="Szczegóły miesiąca telefon" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/13_tablet_poziom_analizy_szczegoly_miesiaca.jpg" alt="Szczegóły miesiąca tablet dialog" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>Więcej i Przypomnienia</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/42_przypomnienia_przebieg_i_data.jpg" alt="Przypomnienia telefon" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/09_tablet_poziom_wiecej_przypomnienia.jpg" alt="Więcej i Przypomnienia tablet" width="460"></td>
  </tr>
</table>
</div>

---

## 9. Testowanie i instrukcja uruchomienia projektu

Poniżej rozdzielono dwie niezależne ścieżki: szybką instalację gotowej aplikacji na telefonie oraz uruchomienie, kompilację i testy projektu ze źródeł na czystym komputerze.

### 9.1. Uruchomienie aplikacji (dla użytkownika)

Jeśli chcesz wyłącznie przetestować lub używać aplikacji na telefonie z **Androidem 13.0 (API 33)** lub nowszym:

1. Pobierz najnowszą podpisaną wersję Release: **[Pobierz app-release.apk](https://github.com/Deskalisko/PUM/releases/latest/download/app-release.apk)** (wszystkie wydania: [GitHub Releases](https://github.com/Deskalisko/PUM/releases/)).
2. Otwórz pobrany plik `.apk` na urządzeniu i potwierdź zgodę na instalację z przeglądarki lub menedżera plików.
   - _Uwaga dla urządzeń Huawei:_ przy instalacji spoza AppGallery system może wyświetlić ostrzeżenie bezpieczeństwa o braku weryfikacji w sklepie. Możesz je pominąć przyciskiem instalacji.
3. Po pierwszym uruchomieniu pojawi się **13-krokowy instruktaż („Instruktor”)** pokazujący główne ekrany oraz widżet i skróty na pulpicie. Gdy dodasz już pojazd, możesz go włączyć ponownie w zakładce **Więcej → Instruktor**.
4. Aplikacja służy do prowadzenia własnych pojazdów. Na pustym ekranie startowym kliknij **Dodaj pojazd**, żeby zacząć od zera. Jeśli chcesz najpierw sprawdzić wykresy i historię na gotowych danych, pobierz **[motolog_demo_flota.csv](https://github.com/Deskalisko/PUM/releases/latest/download/motolog_demo_flota.csv)** (377 wpisów z lat 2024-2026 dla 4 pojazdów: Toyota RAV4 PHEV, Skoda Octavia LPG+PB95, Volkswagen Golf TDI i Yamaha MT-07) i kliknij **Importuj historię (CSV)** na ekranie startowym albo później **Więcej → Import z CSV**. Import scala nowe pojazdy i wpisy bez kasowania istniejących.

### 9.2. Uruchomienie i budowanie projektu (dla dewelopera)

#### Wymagane narzędzia i wersje

| Technologia / Narzędzie         | Wersja                                              | Opis i link                                                                                                                  |
| :------------------------------ | :-------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------- |
| **Android Studio**              | Obsługujące AGP 9.5+                                | Oficjalne IDE do budowy, emulatora i podglądu Compose. [Pobierz Android Studio](https://developer.android.com/studio)        |
| **JDK**                         | 17–24                                               | Wymagane do uruchamiania Gradle (kompilacja bajtkodu ustawiona na Java 11). Android Studio ma wbudowany JBR.                 |
| **Android SDK**                 | `compileSdk` / `targetSdk` **37** (`minSdk` **33**) | Instalowane przez _SDK Manager_ wewnątrz Android Studio.                                                                     |
| **Gradle (Wrapper)**            | **9.9.1**                                           | Dołączony w repozytorium (`gradlew` / `gradlew.bat`); nie wymaga osobnej instalacji.                                         |
| **AGP / Kotlin / KSP**          | **9.5.1** / **2.2.10** / **2.2.10-2.0.2**           | Pobierane automatycznie podczas synchronizacji projektu (`MotoLog/gradle/libs.versions.toml`).                               |
| **Room / Compose BOM / ML Kit / Glance** | **2.7.0** / **2026.02.01** / **16.0.1** / **1.3.0-alpha02** | Główne zależności pobierane z Maven Central / Google Maven.                                                                  |
| **Python 3** _(opcjonalnie)_    | 3.10+                                               | Wyłącznie do uruchomienia generatora i testów OCR w `README/ocr_testy/`. [Pobierz Python](https://www.python.org/downloads/) |

#### Przygotowanie środowiska krok po kroku

1. **Pobranie kodu:** sklonuj repozytorium albo wypakuj archiwum projektu:
   ```powershell
   git clone https://github.com/Deskalisko/PUM.git
   cd PUM\MotoLog
   ```
2. **Otwarcie w Android Studio:** wybierz **File → Open** i wskaż katalog `MotoLog` (ten, który zawiera `settings.gradle.kts` i `gradlew.bat`).
3. **Pobranie SDK i synchronizacja:** po pierwszym otwarciu Android Studio utworzy plik `local.properties` ze ścieżką do lokalnego Android SDK i uruchomi _Gradle Sync_. Jeśli synchronizacja zgłosi brak **SDK Platform 37**, zainstaluj ją w **Tools → SDK Manager → SDK Platforms**.
4. **Uruchomienie na telefonie lub emulatorze:**
   - W Android Studio wybierz emulator z **Android 13+ (API 33+)** albo podłącz fizyczny telefon z włączonym debugowaniem USB i kliknij **Run**.
   - Z linii poleceń:
     ```powershell
     cd MotoLog
     .\gradlew.bat assembleDebug
     # lub bezpośrednio na podłączony telefon / emulator:
     .\gradlew.bat installDebug
     ```
5. **Uruchomienie testów:**

   ```powershell
   # Testy jednostkowe JVM oraz widoki Compose w Robolectric 4.16:
   .\gradlew.bat testDebugUnitTest

   # Testy instrumentalne (wymaga uruchomionego emulatora lub telefonu):
   .\gradlew.bat connectedDebugAndroidTest

   # Opcjonalnie testy parsera OCR w Pythonie:
   cd ..\README\ocr_testy
   python generuj_zestaw_paragonow.py --count 600 --seed 123
   python test_receipt_parser.py
   ```

   Zestaw testów JVM obejmuje między innymi `RecurrenceScheduleTest` (w tym `activeForForecastKeepsSeparateSeriesWithSameTotal`), `HistoryFilterTest`, `AnalyticsMonthBreakdownTest`, `PermissionCheckPolicyTest`, `MotoLogWidgetStateTest` oraz testy Compose z Robolectric w `HistoryAndAnalyticsDrillDownTest`.

6. **Budowanie podpisanego Release (opcjonalne):** plik `MotoLog/keystore.properties` nie jest przechowywany w repozytorium. Do własnej kompilacji produkcyjnej możesz dodać lokalny `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) albo użyć standardowego wariantu `assembleDebug`.

#### Najczęstsze problemy na świeżym środowisku

- **Błąd `SDK location not found`:** otwórz projekt w Android Studio, aby wygenerował `MotoLog/local.properties`, albo utwórz go ręcznie z wpisem `sdk.dir=C:\\Users\\<nazwa>\\AppData\\Local\\Android\\Sdk` (na Linux/macOS odpowiednia ścieżka do katalogu SDK).
- **Brak pamięci lub zawieszenie Gradle przy pierwszym imporcie:** upewnij się, że używasz wbudowanego w Android Studio JDK (17–24) oraz masz dostęp do internetu przy pierwszym pobraniu zależności i modelu `mlkit:text-recognition`.
- **Komunikat o zbyt wąskim ekranie:** minimalna obsługiwana szerokość okna to `320 dp`. Na emulatorze o mniejszej rozdzielczości wybierz standardowy profil telefonu.
- **Brak testów danych na czystej instalacji:** przykładowe pliki CSV znajdują się w [motolog_demo_flota.csv](https://github.com/Deskalisko/PUM/releases/latest/download/motolog_demo_flota.csv) oraz `MotoLog/app/src/test/resources/motolog_sample.csv`.

---

## 10. Podsumowanie

W ramach projektu powstała działająca aplikacja mobilna MotoLog na Androida oraz dokumentacja opisująca jej ostateczną architekturę, bazę Room (v3), kluczowe mechanizmy (dwufazowy zasięg, OCR paragonów offline, CSV i przypomnienia) oraz interfejs w Material Design 3. Część analityczna (wymagania `WF-01`–`WF-17`, `WNF-01`–`WNF-06`, reguły `RB-01`–`RB-07` i diagramy UML) została przeniesiona z etapu projektowania i dopasowana do tego, jak aplikacja faktycznie działa.

### 10.1. Najważniejsze decyzje projektowe

- **Natywny Android i wzorzec MVVM:** wybór Kotlina oraz Jetpack Compose z Material Design 3 upraszcza pracę z systemowymi alarmami i plikami, a podział na warstwy z lekkim kontenerem zależności (`AppContainer`) pozwala uniknąć ciężkich frameworków przy skali pojedynczej aplikacji.
- **Relacyjny schemat SQLite i Room (v3):** wydzielenie źródeł zasilania do osobnej tabeli, rozbicie podtypów wydatków na relacje 1:1 oraz zapis kwot jako liczb całkowitych w groszach (`Long`/`INTEGER`) eliminują puste kolumny i błędy zaokrągleń.
- **Praca bez własnego serwera:** bazę danych, wbudowany moduł OCR (ML Kit), powiadomienia (`AlarmManager`) oraz wymianę danych w CSV (41 kolumn) przez Storage Access Framework zrealizowano lokalnie na urządzeniu, bez zakładania kont użytkowników.

### 10.2. Ograniczenia, napotkane problemy i rzeczy do dopracowania

Przyjęty model lokalny oznacza, że dane zapisane na jednym telefonie nie synchronizują się automatycznie między urządzeniami domowników czy współwłaścicieli — ich przeniesienie wymaga eksportu i importu pliku CSV. Wbudowany na urządzeniu OCR zwiększa rozmiar paczki instalacyjnej i przy bardzo zniszczonych lub wyblakłych paragonach może wymagać ręcznej korekty pól. Z kolei przypomnienia przebiegowe zależą od regularnego aktualizowania stanu licznika przez kierowcę.

**Napotkane problemy rozwiązane w trakcie realizacji:**

- obsługa wielopaliwowych i pomiętych paragonów (geometryczna rekonstrukcja wierszy po współrzędnych i testy na 600 próbkach w Pythonie przed przeniesieniem do Kotlina),
- dopasowanie powiadomień do wymogów Androida 13+ i Google Play (rezygnacja z `SCHEDULE_EXACT_ALARM`, pytanie o uprawnienie dopiero przy konfiguracji alertów),
- dwufazowe wyliczanie zasięgu w hybrydach PHEV i autach z LPG, atomowość importu CSV w jednej transakcji Room oraz odchudzenie APK przez migrację ikon na Material Symbols.

### 10.3. Rozwój po zakończeniu projektu uczelnianego

Ostateczną wersją oddawaną na uczelnię jest wydanie **`v1.0.2`** (Android 12+, API 31). Diagramy UML z rozdziału 3 oraz schematy z rozdziału 5 (`Projekt_PUM_MotoLog.simp`) zostają jako archiwalny zapis tego etapu. Wszystkie późniejsze wydania (od **`v1.0.3`** wzwyż) to już mój prywatny rozwój aplikacji pod własny użytek, bez przerysowywania diagramów i bez zmian w bazie Room v3 (`dbdiagram.txt` pozostaje aktualny).

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Kod</th>
      <th align="left">Rodzaj zmiany</th>
      <th align="left">Opis</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><code>UC-P1</code> / <code>WF-P1</code></td>
      <td>Zmodyfikowany (<code>UC07</code>, <code>WF-06</code>)</td>
      <td>Historia z 7 kategoriami filtrów (doszły <em>Leasing</em> i <em>Inne</em>), arkuszem sortowania (4 tryby) i zakresu dat (<code>MotoLogDateRangeDialog</code>), etykietami aut na wpisach oraz podsumowaniem aktywnych filtrów w karcie <em>WIDOCZNE WPISY</em>. Rozwinięty selektor zwija się przed otwarciem filtrów.</td>
    </tr>
    <tr>
      <td><code>UC-P2</code> / <code>WF-P2</code></td>
      <td>Nowy (rozszerza <code>UC09</code>, <code>WF-09</code>)</td>
      <td>Klikalne słupki miesięcy i dni na wykresie <em>Koszty w czasie</em> w Analizach. Otwierają adaptacyjne okno szczegółów (arkusz ~88% na telefonie, wyśrodkowany dialog na tablecie) z kosztem, spalaniem per paliwo oraz udziałem pojazdów i kategorii. Kliknięcie kategorii lub auta przechodzi do Historii posortowanej od najdroższych (<code>COST_DESC</code>).</td>
    </tr>
    <tr>
      <td><code>UC-P3</code> / <code>WF-P3</code></td>
      <td>Nowy (rozszerza <code>UC18</code>, <code>WF-17</code>)</td>
      <td>Okresowe sprawdzanie brakujących uprawnień (<code>PermissionCheckDialog</code>) co 30 dni lub 300 uruchomień z wyjaśnieniem po co są zgody, przejściem do ustawień systemowych i opcją <em>Nie pokazuj więcej</em>.</td>
    </tr>
    <tr>
      <td><code>UC-P4</code> / <code>WF-P4</code></td>
      <td>Nowy (wydanie prywatne <code>v1.0.4+</code>)</td>
      <td>Widżet pulpitu 4×1 (Jetpack Glance <code>1.3.0-alpha02</code>, zmniejszalny do <code>180 dp</code>) z pionowym przewijaniem kart pojazdów (natywny snap-scrolling na Androidzie 17), bieżącym przewidywanym zasięgiem i przyciskami <em>+ Tankowanie</em> oraz <em>+ Wydatek</em>. Zaktualizowany 13. krok instruktażu opisuje widżet i skróty.</td>
    </tr>
    <tr>
      <td><code>UC-P5</code> / <code>WF-P5</code></td>
      <td>Nowy (wydanie prywatne <code>v1.0.4+</code>)</td>
      <td>App Shortcuts po przytrzymaniu ikony MotoLog (<em>+ Tankowanie</em>, <em>Skanuj paragon</em> z automatycznym uruchomieniem aparatu OCR oraz <em>+ Wydatek</em>) z własnymi ikonami w palecie aplikacji. Przy więcej niż jednym aucie otwierają minimalistyczne okno <em>Wybierz pojazd</em> (bez przycisków Anuluj/Kontynuuj: klik w pojazd od razu otwiera formularz).</td>
    </tr>
    <tr>
      <td><code>RB-P1</code></td>
      <td>Nowa reguła</td>
      <td>Komunikat o uprawnieniach nie pojawia się przy pierwszym starcie, w trakcie instruktażu ani wtedy, gdy wszystkie wymagane uprawnienia są już włączone.</td>
    </tr>
    <tr>
      <td><code>RB-P2</code></td>
      <td>Korekta prognozy</td>
      <td>W <code>RecurrenceSchedule.activeForForecast</code> serie rat leasingu grupowane są po pojeździe, liczbie rat i znormalizowanej nazwie wydatku, więc dwie osobne umowy o tej samej liczbie rat nie znikają z prognozy.</td>
    </tr>
    <tr>
      <td><code>RB-P3</code></td>
      <td>Nowa reguła (wydanie prywatne <code>v1.0.4+</code>)</td>
      <td>Pojazdy w selektorze (w całej aplikacji i na widżecie) sortowane są zawsze od ostatnio używanych (MRU, klucz DataStore <code>recent_vehicle_ids</code>). Selektor to jedna wspólna karta MD3 bez powtarzania aktywnego auta na liście pod spodem; po kliknięciu innego pojazdu najpierw płynnie się zwija, a dopiero potem przestawia wybór na górę.</td>
    </tr>
    <tr>
      <td><code>WNF-P1</code></td>
      <td>Zmiana wymagań (wydanie prywatne <code>v1.0.4+</code>)</td>
      <td>Minimalna wersja systemu podniesiona z Androida 12 (API 31) na <strong>Androida 13 (API 33)</strong>, co daje natywne ikony monochromatyczne i spójny model powiadomień. Dodano też nową adaptacyjną ikonę aplikacji (wskaźnik zasięgu, wersja monochromatyczna i splash) oraz źródła <code>512×512</code> w <code>MotoLog/assets/icon/</code>.</td>
    </tr>
    <tr>
      <td><code>UC-P6</code> / <code>WF-P6</code></td>
      <td>Nowy (wydanie prywatne <code>v1.0.5+</code>)</td>
      <td>Przypomnienie o ręcznym eksporcie CSV co 30 dni (gdy w garażu są dane i automat jest wyłączony, z opcją <em>Nie pokazuj więcej</em> i ponownym włączeniem w Ustawieniach) oraz opcjonalna automatyczna kopia CSV przez SAF (wybór folderu raz, interwał 7/14/30/60 dni, limit 1–10 kopii). Przy starcie aplikacji zapisuje spójną migawkę z Room pod blokadą UI, a starsze pliki usuwa dopiero po poprawnym zapisie nowego. Kopia obejmuje całą bazę Room (bez zdjęć na dysku i ustawień <code>DataStore</code>).</td>
    </tr>
    <tr>
      <td><code>UC-P7</code> / <code>WF-P7</code></td>
      <td>Zmodyfikowany (wydanie prywatne <code>v1.0.5+</code>)</td>
      <td>Zakładka <em>Więcej</em> przemianowana na <strong><em>Ustawienia</em></strong> i ułożona w 5 prostych kategorii (<em>Wygląd i język</em>, <em>Powiadomienia</em>, <em>Dane i kopia CSV</em>, <em>Dostępność</em>, <em>Pomoc i informacje</em>) w stylu ustawień Androida (jeden poziom głębokości na telefonie, układ dwóch paneli na tablecie). <em>Przypomnienia</em> połączone z <em>Powiadomieniami</em> jako rozwijana lista podzielona na przebiegowe i datowe.</td>
    </tr>
    <tr>
      <td><code>UC-P8</code> / <code>WF-P8</code></td>
      <td>Nowy (wydanie prywatne <code>v1.0.5+</code>)</td>
      <td>Klikalne słupki zużycia w Analizach. Otwierają szczegóły odcinka między pełnymi tankowaniami (dystans, ilość, koszt, <code>zł/km</code> wyłącznie za paliwo i lista tankowań z przejściem do edycji). Przy autach wielopaliwowych inne źródła pokazują się osobno i tylko wtedy, gdy miały tankowanie wewnątrz tego samego zakresu przebiegu.</td>
    </tr>
  </tbody>
</table>
</div>

W kolejce pomysłów na przyszłość zostają między innymi **OCR dla wydatków** (faktury i paragony z warsztatu lub ubezpieczeń) oraz osobny **koszt za km całego pojazdu (TCO)** uwzględniający też serwis, polisy i opłaty.

Dodatkowo instruktaż rozbudowano do **14 kroków** (nowy krok 10 pokazuje podgląd obu klikalnych wykresów, a krok 14 podgląd widżetu i skrótów; wygładzono też przejście z kroku 1 na 2), w całej aplikacji zamieniono etykiety <em>spalanie</em> na uniwersalne <em>zużycie</em>, poprawiono płynne zamykanie arkusza filtrów w Historii i naprawiono przesuwanie pionowych zdjęć w kadrowaniu.

---

## 11. Prompty projektu i prywatność

### 11.1. Materiały dodatkowe i prompty

- **Prompty projektu:** wybrane, najważniejsze prompty użyte podczas tworzenia aplikacji, bazy, testów OCR, układu adaptacyjnego oraz zmian powydaniowych znajdują się w pliku **[README/prompt.txt](README/prompt.txt)** (<a href="README/prompt.txt" target="_blank">otwórz prompt.txt w nowej karcie</a>). Nie udało się zebrać pełnej historii wszystkich rozmów, bo zacząłem je spisywać dopiero po części prac, więc jest to tylko to, co udało się odtworzyć i dopisać na bieżąco.
- **Schemat bazy danych (DBML):** pełna definicja 11 tabel Room v3 z kluczami i indeksami znajduje się w pliku **[README/dbdiagram.txt](README/dbdiagram.txt)**.
- **Projekt UML i makiet (Software Ideas Modeler):** wszystkie diagramy i makiety w wersji polskiej oraz angielskiej (`*_en`) znajdują się w pliku **[README/Projekt_PUM_MotoLog.simp](README/Projekt_PUM_MotoLog.simp)**.
- **Testowy zestaw OCR (Python):** skrypty generujące 600 paragonów i testy dokładności leżą w katalogu **[README/ocr_testy/](README/ocr_testy/)**.
- **Wstępne szkice MD3:** ręcznie rozrysowane ekrany na telefony i tablet znajdują się w **[README/Zdjecia_diagramy/Dominik Kuraś.pdf](README/Zdjecia_diagramy/Dominik%20Kura%C5%9B.pdf)**.

### 11.2. Wykorzystane modele AI

Aplikacja i dokumentacja powstawały z pomocą kilku modeli językowych. Po udostępnieniu orkiestratora głównym koordynatorem został Gemini Neon, a mniejsze modele wykonywały konkretne zadania wdrożeniowe lub audytowe.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Model</th>
      <th align="left">Szacowany udział</th>
      <th align="left">Do czego służył</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Gemini Neon (Orchestrator)</strong></td>
      <td>Główny koordynator</td>
      <td>Planowanie prac, rozdzielanie zadań i zarządzanie mniejszymi modelami (przez pewien czas także DeepSeek 4.1 Flash).</td>
    </tr>
    <tr>
      <td><strong>Gemini Hydrogen</strong></td>
      <td>ok. 30%</td>
      <td>Znaczna część implementacji aplikacji.</td>
    </tr>
    <tr>
      <td><strong>Gemini Helium</strong></td>
      <td>Najnowsze poprawki</td>
      <td>Większość bieżących i szybkich poprawek w ostatnim etapie.</td>
    </tr>
    <tr>
      <td><strong>DeepSeek 4.1 Flash / Pro</strong></td>
      <td>ok. 10-20%</td>
      <td>Planowanie, testowanie i audyty (wersja 4.1 Flash była też przez chwilę kierowana przez orkiestratora Neon).</td>
    </tr>
  </tbody>
</table>
</div>

Podczas prac nie korzystano z modeli Gemini Carbon, Gemini Argon, Anthropic ani OpenAI.

### 11.3. Prywatność i Twoje dane

- Cała historia pojazdów, tankowań, wydatków, przypomnień i zdjęć pozostaje lokalnie w pamięci urządzenia (`android:allowBackup="false"`, wykluczenia w `backup_rules.xml` oraz `data_extraction_rules.xml`).
- Aplikacja nie wymaga zakładania konta, nie zawiera reklam ani trackerów analitycznych, a model OCR (ML Kit v2) działa offline.
- Jedyne opcjonalne połączenie sieciowe obsługuje ręczne wysyłanie zgłoszeń błędów w zakładce **Więcej → Zgłoś problem** (opis i maksymalnie 2 zrzuty ekranu wybrane przez użytkownika w _Photo Picker_, przesyłane przez Cloudflare Worker do GitHub Issues).
- Pełna treść dokumentu: **[Polityka prywatności MotoLog](https://deskalisko.github.io/PUM/privacy-policy.html)**.
