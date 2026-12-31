# Wojankowóz – dodatek do Automobility (Forge 1.20.1)

Dodaje do [Automobility](https://modrinth.com/mod/automobility) ramę i koła Wojankowozu.

**Instalacja:** wrzuć do folderu `mods` Automobility (wersja Forge 1.20.1) oraz `wojan_car-forge-1.20.1-1.0.0.jar`.

**W grze:** gotowe auto jest w kreatywnej karcie z gotowymi autami Automobility.
W survivalu ramę i koła robi się na stole mechanika (Auto Mechanic Table), a składa w Automobile Assembler.

**Budowanie:** `./gradlew build` w tym folderze (jar Automobility pobiera się sam z Modrinth).

**Model:** `python tools/convert.py wojankowoz.glb` generuje na nowo siatkę i teksturę.
Skalę ustawia `SCALE`; po jej zmianie trzeba też przeliczyć liczby w `WojanCarMod.java`.
