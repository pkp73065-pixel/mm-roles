# Koło Fortuny (Fabric 1.21.11, mod kliencki)

## Kompilacja
1. Zainstaluj JDK 21 (np. Eclipse Temurin 21) i zaznacz dodanie do PATH/JAVA_HOME.
2. Windows: kliknij dwukrotnie `buduj.bat` (potrzebny internet, pierwszy raz trwa dłużej).
   Linux/macOS: mając Gradle 9.2+, uruchom `gradle build`.
3. Plik moda: `build/libs/kolofortuny-1.0.0.jar` (nie ten z dopiskiem `-sources`).

## Instalacja
1. Zainstaluj Fabric Loader dla 1.21.11.
2. Do `.minecraft/mods` wrzuć Fabric API (dla 1.21.11) oraz `kolofortuny-1.0.0.jar`.

## Obsługa
- X otwiera i zamyka GUI (w polu tekstowym X wpisuje literę). ESC też zamyka.
- DODAJ, wpisz nazwę, Enter lub ✔. Lista przewija się kółkiem myszy.
- Dane: `.minecraft/config/kolofortuny.json`.
- X jest też domyślnie klawiszem "Wczytaj pasek szybkiego wyboru" (tryb kreatywny).
  W razie konfliktu zmień jeden z nich w Opcje > Sterowanie.

## Uwagi
- Przyciski, strzałka, środek koła i krzyżyki to wycinki z Twojego obrazka.
- Koło ma około 14 pól; każda pozycja dostaje tyle samo (7 lub 14 pozycji = dokładnie 14 pól).
- Dźwięk w GUI: M włącza/wyłącza, strzałki lewo/prawo zmieniają głośność.
