# Edzésnapló

Java + JavaFX + SQLite alapú edzésnapló (féléves projekt váza).

## Követelmények
- JDK 21
- Maven 3.8+

## Futtatás
```bash
mvn javafx:run
```
IDE-ből (IntelliJ / Eclipse) a `hu.edzesnaplo.Launcher` osztály `main` metódusát indítsd.

## Adatok helye
Az SQLite adatbázis a `~/.edzesnaplo/edzesnaplo.db` fájlban jön létre az első indításkor.

## Struktúra
```
src/main/java/hu/edzesnaplo/
├── App.java / Launcher.java   belépési pontok
├── model/                     Gyakorlat, Edzes, EdzesTetel
├── db/Database.java           kapcsolat + táblák létrehozása
├── dao/                       CRUD műveletek (JDBC)
├── service/CsvExporter.java   CSV export (fájlkezelés)
└── view/                      JavaFX felület (EdzesTab, GyakorlatTab)
```

## Mi működik most
- Edzések felvétele, listázása, törlése
- Gyakorlatok felvétele, listázása, törlése
- Edzések exportálása CSV fájlba

## Következő lépések (ötletek)
1. Edzés részletező nézet: `EdzesTetel` felvétele egy edzéshez (gyakorlat, sorozat, ismétlés, súly)
2. Edzés szerkesztése (az `EdzesDao.update` már kész)
3. Szűrés dátum / gyakorlat szerint
4. Statisztika + `LineChart` a súlyok alakulásáról
5. CSV import, beállítások fájl (`settings.properties`)
6. Egységtesztek a DAO rétegre (JUnit 5)
