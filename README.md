# Kutuphane Otomasyonu

Java Swing ve JDBC (MariaDB) ile yazilmis kutuphane otomasyonu.

## Ozellikler
- Kitap listeleme, arama ve filtreleme (kategori, dil)
- Vatandas girisi ve kitap odunc alma
- Kutuphane haritasi (JXMapViewer)

## Gereksinimler
- Java 21
- MariaDB (veritabani adi: Library)
- Asagidaki jar dosyalari (Eclipse > Build Path'e eklenmeli):
  - mariadb-java-client-3.5.10.jar
  - jxmapviewer2-2.8.jar
  - commons-logging-1.3.0.jar

## Paketler
- `Model`  : Kitap, User, Vatandas, Loan
- `View`   : Swing ekranlari
- `Helper` : veritabani baglantisi ve yardimci siniflar
