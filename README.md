# Uživatelská příručka: Rastrový grafický editor (Klon MS Malování)

Tento program je klasický rastrový grafický editor, který umožňuje kreslit tvary, vybarvovat plochy a manipulovat s pixely přímo na plátně.

## Základní nástroje pro kreslení

Většina tvarů funguje na principu dvou kliknutí (nebo kliknutí a tažení). Při tažení se na plátně ukazuje dočasný náhled.

* **Čára, Obdélník, Kružnice:** Klikněte levým tlačítkem myši na plátno pro určení počátečního bodu. Táhněte myší na požadovanou velikost a puštěním tlačítka tvar trvale vykreslíte.
* **Polygon (Mnohoúhelník):**
  Tento nástroj funguje jinak než ostatní. Levým tlačítkem myši postupně vyklikávejte jednotlivé rohy (lomené body) tvaru. Jakmile máte tvar hotový, klikněte **pravým tlačítkem myši** pro jeho ukončení a uložení do plátna.

## Úpravy a manipulace s plátnem

* **Guma:**
  Funguje jako klasický štětec. Kliknutím a tažením myši přepisujete obraz na plátně aktuálně nastavenou barvou pozadí.
* **Plechovka (Vybarvení):**
  Klikněte do jakéhokoliv uzavřeného prostoru. Nástroj automaticky najde hranice (pixely jiné barvy) a celou oblast inteligentně vyplní zvolenou barvou.
* **Magický přesun (Drag):**
  Unikátní nástroj pro manipulaci s nakreslenými objekty. Vyberte nástroj, klikněte na jakoukoliv nakreslenou čáru nebo barevný flek a držte tlačítko. Program automaticky vyřízne všechny spojené pixely této barvy a umožní vám je tažením přesunout na nové místo.

##  Nastavení vzhledu

Před nebo během kreslení si můžete v menu upravovat vlastnosti nástrojů:
* **Barva:** Změna barvy pro kreslení obrysů nebo vybarvování.
* **Barva pozadí:** Změna barvy, kterou používá Guma, nebo kterou lze smazat celé plátno.
* **Tloušťka:** Nastavení šířky stopy v pixelech. Funguje pro všechny tvary i pro Gumu.
* **Styl čáry:** Vyberte si mezi plnou (Solid), čárkovanou (Dashed) a tečkovanou (Dotted) čarou. Mezery se dynamicky přepočítávají podle tloušťky čáry.

## Klávesové zkratky a triky

* **Rovné čáry (Shift):** Pokud při kreslení Čáry nebo Polygonu podržíte na klávesnici klávesu `Shift`, čára se automaticky "přicvakne" na násobky 45 stupňů. Lze tak snadno kreslit dokonale vodorovné, svislé nebo diagonální linky.
* **Smazání plátna:** Tlačítkem pro vymazání plátna ("Clear") se celá plocha okamžitě zalije aktuálně nastavenou barvou pozadí a zruší se všechny rozpracované tvary.