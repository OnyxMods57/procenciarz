# Procenciarz

Mod na Fabric dla Minecrafta 1.21 – 1.21.11 (jeden plik na wszystkie te wersje).

## Działanie

Wyceluj w gracza, a na ekranie pojawi się procent dodatkowych obrażeń z opisu przedmiotu, który trzyma w ręce.
Napis nie ma ramek ani tła i nie pokazuje graczy za ścianą ani niewidzialnych.

Ustawienia otwiera klawisz `U` (do zmiany w Opcje → Sterowanie → Procenciarz) albo lista Mod Menu:

- **Treść** – sam procent, linia z obrażeniami, wszystkie procenty albo cały opis; do tego nazwa przedmiotu, nick,
  zaklęcia, klątwa znikania i porównanie z twoim mieczem
- **Wygląd** – rozmiar, krycie, czcionka, cień, kolor (także zależny od procentu) i płynne pojawianie
- **Celowanie** – zasięg, czas znikania, najmniejszy procent, liczba linii, łatwiejsze celowanie, tylko miecze, druga ręka
- **Miejsce** – przesuwanie napisu na małym podglądzie albo na całym ekranie, wyrównanie i domyślne ustawienia

Dodatkowe obrażenia są rozpoznawane po polsku i angielsku, też bez polskich znaków i zapisane ozdobnymi literami.

## Budowanie

Potrzebna jest Java 25.

Windows:

```
.\gradlew.bat test bundle
```

Linux / macOS:

```
./gradlew test bundle
```

Gotowy plik pojawi się w folderze `gotowe`.

## Układ kodu

- `src` – wspólna część moda i testy
- `game` – kod gry wspólny dla wszystkich wersji
- `compat` – różnice między wersjami Minecrafta
- `narzedzia` – skrypt, który rysuje grafiki okna i litery napisu (Python i Pillow)

Okno i napis używają czcionki Inter Tight na licencji SIL OFL 1.1 (`narzedzia/OFL.txt`).
