# Kütüphane Otomasyonu

Java Swing ve JDBC (MariaDB) ile yazılmış masaüstü kütüphane otomasyonu. Vatandaş ve yönetici olmak üzere iki ayrı paneli vardır. Yönetici panelinde, bilgisayarda yerel olarak çalışan bir dil modeliyle Türkçe soru sorulabilen bir asistan bulunur.

## Özellikler

### Vatandaş
- Kayıt olma ve giriş
- Kitap adı veya yazara göre arama, kategori ve dil filtresi
- Kitap kartına tıklayınca kapak, bilgiler ve özet penceresi
- Ödünç alma (aynı anda en fazla 2 kitap, süre 1 ay) ve iade
- Kitaplara yorum yazma
- Kütüphane haritası (JXMapViewer)

### Yönetici
- Kitap ekleme ve düzenleme
- Kullanıcı ekleme, pasife alma ve tekrar aktif etme
- Ödünç takibi (gecikenler kırmızı görünür)
- Yorumları görme ve silme
- İstatistik panosu: özet kartları, en çok alınan kitaplar, kategori pastası, aylık ödünç ve iade
- Asistan: Türkçe soru sorulur, model SQL yazar, sonuç yazı veya grafik olarak gösterilir

## Güvenlik notları
- Şifreler veritabanında PBKDF2 ile hash'lenmiş olarak saklanır.
- Sorgularda kullanıcıdan gelen değerler `PreparedStatement` ile verilir.
- Asistanın yazdığı SQL, yalnızca okuma yetkisi olan ayrı bir veritabanı kullanıcısıyla çalıştırılır. Bu kullanıcı şifre ve e-posta sütunlarını okuyamaz. Çalıştırılan sorgu ekranda gösterilir.

## Asistan nasıl çalışır

```
soru  ->  yerel model (Ollama) SQL yazar  ->  salt okunur kullanıcı çalıştırır  ->  yazı / grafik
```

Kullanılan model küçüktür (`qwen3:4b`). Karmaşık sorularda hatalı sorgu yazabilir; bu yüzden sorgu her zaman sonuçla birlikte gösterilir.

## Gereksinimler
- Java 21
- MariaDB (veritabanı adı: `Library`)
- Asistan için: [Ollama](https://ollama.com) ve `qwen3:4b` modeli (isteğe bağlı)
- Aşağıdaki jar dosyaları:
  - mariadb-java-client-3.5.10.jar
  - jxmapviewer2-2.8.jar
  - commons-logging-1.3.0.jar
  - jfreechart-1.5.6.jar
  - gson-2.15.0.jar

## Kurulum
1. Projeyi Eclipse'e aktarın (File > Import > Existing Projects into Workspace).
2. Jar dosyalarını indirip Build Path'e ekleyin. `.classpath` içindeki yollar geliştiricinin bilgisayarına aittir, kendi yollarınızla değiştirmeniz gerekir.
3. MariaDB'de `Library` veritabanını, tablolarını (`user`, `books`, `loans`, `comments`) ve kullanıcıları oluşturun.
4. `db.properties.ornek` dosyasını `db.properties` adıyla proje köküne kopyalayıp kendi bilgilerinizi yazın.
5. Asistanı kullanacaksanız: `ollama pull qwen3:4b`
6. `View/AnaSayfaGUI.java` dosyasını çalıştırın.

## Paketler
- `Model`  : veri sınıfları ve veritabanı işlemleri
- `View`   : Swing ekranları
- `Helper` : veritabanı bağlantısı, şifre hash'leme, asistan ve yardımcı sınıflar

## Kullanılan teknolojiler
Java 21, Swing, JDBC, MariaDB, JFreeChart, Gson, JXMapViewer, Ollama
