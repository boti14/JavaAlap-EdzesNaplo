# Java alap - Edzés Napló projekt

Készítők: Kuknyó Imre, Poroszka Martin, Szendrei Botond + Gemini

THE - 2026

## A projektről

Java Swing alapú asztali edzésnaplózó alkalmazás SQLite adatbázissal (`edzes_alkalmak` és `edzes_gyakorlatok` táblák, `ON DELETE CASCADE` kapcsolattal). A program a demózhatóság érdekében egy előre feltöltött mintaadatot tartalmazó adatbázissal (`data/edzesnaplo_v2.db`) érkezik.

## Főbb funkciók

- **Adatfelvitel:** új edzésalkalmak (dátum, felosztás) és a hozzájuk tartozó gyakorlatok (gyakorlat neve, súly, ismétlésszám) tranzakciós mentése.
- **Listázó és szűrő:** rögzített alkalmak megtekintése, szűrés gyakorlatnév és/vagy dátum alapján.
- **Módosító / Törlő:** alkalmak és egyedi gyakorlatsorok szerkesztése vagy törlése.
- **Statisztikák:** összesített darabszámok, összvolumen, felosztásonkénti bontás és gyakorlatonkénti maximális súly.
- **Edzőterem kereső:** edzőtermek keresése településnév alapján az OpenStreetMap / Overpass API segítségével, háttérszálon (`SwingWorker`), böngészős térkép-megnyitással.

## Futtatás

1. Klónozd vagy töltsd le a repót, és nyisd meg a projektet **IntelliJ IDEA**-ban (vagy más Java IDE-ben).
2. Győződj meg róla, hogy az `src/resources/sqlite-jdbc-3.54.1.0.jar` hozzá van adva a projekt könyvtáraihoz (`classpath`).
3. Futtasd az **`UiAblak`** osztály `main` metódusát.

## Projektstruktúra (főbb fájlok)

- `src/UiAblak.java` – főablak és `CardLayout` alapú navigáció (belépési pont)
- `src/AdatbazisKezelo.java` – SQLite kapcsolat (`jdbc:sqlite:data/edzesnaplo_v2.db`) és CRUD műveletek
- `src/EdzesAlkalom.java`, `src/GyakorlatTetel.java` – adatmodellek
- `src/AdatfelvitelPanel.java`, `src/ListazoPanel.java`, `src/ModositoTorloPanel.java`, `src/StatisztikaPanel.java` – a naplózó nézetei
- `src/EdzoteremKereso.java`, `src/EdzoteremTerkepPanel.java` – Overpass API alapú edzőterem-kereső
- `data/edzesnaplo_v2.db` – demóadatokat tartalmazó SQLite adatbázis
- `src/resources/sqlite-jdbc-3.54.1.0.jar` – SQLite JDBC driver
