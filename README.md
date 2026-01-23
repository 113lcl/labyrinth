# Labirynt - Generator Pętli w Javie

No, to jest mój projekt na zaliczenie. Robię aplikację w Javie, która generuje losowe labirynty i można sobie klikać na ściany, otwierać drzwi i wysadzać bomby. Wygląda dość fajnie jak się uruchomi :)

## O czym to jest

Aplikacja rysuje labirynt w oknie i możesz:
- Generować nowy labirynt za każdym razem (przycisk robi to automatycznie)
- Klikać na ściany i otwierać/zamykać drzwi 
- Na ścieżce są bomby, które możesz wysadzić klikając na nie
- Cały labirynt jest losowy dzięki algorytmowi DFS

## Co trzeba zainstalować

- **Java 8** lub nowsza (sprawdzisz `java -version` w terminalu)
- Dowolne IDE typu IntelliJ albo Eclipse (nie koniecznie, można też z terminala)

## Jak uruchomić to

### Opcja 1: Z IDE (najprościej)

1. Otwórz projekt w IntelliJ IDEA lub Eclipse
2. Kliknij na `App.java` prawym przyciskiem
3. Wybierz "Run 'App.main()'" - gotowe
4. Powinno się otworzyć okno z aplikacją

### Opcja 2: Terminal (bardziej w stylu hackerskim)

```bash
cd c:\Users\user\Downloads\labyrinth-main\labyrinth-main\labyrinth
javac *.java
java App
```

I już powinno się uruchomić. Proste.

## Jak się to używa

Jak aplikacja się uruchomi:

1. Masz okno z siatkę (16x10)
2. Klikasz przycisk "Generuj labirynt" - on generuje nową mapę
3. Teraz możesz klikać na ściany (krawędzie kratek):
   - Zielona linia = drzwi otwarte
   - Czerwona linia = drzwi zamknięte
   - Jak już masz 2 otwarte drzwi w kratce to nie możesz otworzyć więcej
4. Te czerwone kółka to bomby - klikasz je i klatka robi się czarna

## Kolory znaczą tyle

- **Błękitne kratki** - główna ścieżka (tą idziesz z punktu A do B)
- **Zielona kratka** - START (lewy górny róg)
- **Pomarańczowa kratka** - KONIEC (prawy dolny róg) 
- **Czarne kratki** - tam wysadziła bombę
- **Zielone linie** - otwarte drzwi
- **Czerwone linie** - zamknięte drzwi
- **Czerwone kółka** - bomby (możesz je wysadzić)

## Jak działa algorytm

Robię to algorytmem DFS (depth-first search), o którym mówili nam na wykładzie:

1. Najpierw rozgryza ścieżkę od góry po lewej do dołu po prawej
2. Wybiera następną kratę biorąc pod uwagę dystans do celu (Manhattan distance)
3. Czasem doda jakąś boczną ścieżkę żeby labirynt był trudniejszy (~30% szans)
4. Te boczne ścieżki mają 3-8 kratek
5. Na koniec rozsypuje 3-4 bomby gdzieś na głównej ścieżce

## Pliki w projekcie

```
labyrinth-main/
└── labyrinth/
    ├── App.java       - główne okno, uruchamiane
    ├── Maze.java      - całą logikę labiryntu mam tutaj
    ├── Cell.java      - jedna kratka labiryntu
    ├── MazePanel.java - rysuje labirynt i obsługuje klikanie
    ├── JMyPanel.java  - helper do rysowania (buffering)
    ├── MapSite.java   - abstrakcyjna klasa bazowa
    └── Wall.java      - klasa ściany (nie używam jej wiele)
```

## Notatki

- Labirynt jest zawsze 16x10, ale można zmienić w `MazePanel` konstruktor
- Bomby są losowe, możesz wysadzić je kiedy chcesz
- Jak klikasz poza granicę labiryntu, nic się nie stanie
- Można otwierać i zamykać te same drzwi wiele razy

To tyle, powodzenia w testowaniu! :)
