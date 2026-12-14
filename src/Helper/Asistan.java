package Helper;

import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Scanner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import Model.Istatistik;

public class Asistan {

	// modele veri tabanımızı tanıtan yazı
	private static final String TALIMAT = """
			sen bir MariaDB uzmanısın. Soruya cevap veren tek bir SELECT sorgusu yaz.
			Soruda istenmeyen hiçbir WHERE şartı ekleme.

			Tablolar:
			books(id, name, author_name, publisher, page_number, publish_date, book_count, category, language)
			         loans(id, book_id, user_id, loan_date, due_date, return_date)
			         user(id, name, type, aktif)   -- type: 'vatandas' veya 'yonetici', aktif: 1 veya 0
			         comments(id, book_id, user_id, comment_text, created_at)
			         loans.book_id = books.id, loans.user_id = user.id
			         comments.book_id = books.id, comments.user_id = user.id

			         Örnekler:
			          Soru: Kaç farklı yazar var?
			          SQL: SELECT COUNT(DISTINCT author_name) FROM books

			          Soru: En uzun kitap hangisi?
			          SQL: SELECT name, page_number FROM books ORDER BY page_number DESC LIMIT 1

			          Soru: Teslim edilmemiş kaç ödünç var?
			          SQL: SELECT COUNT(*) FROM loans WHERE return_date IS NULL

			          Soru: Bu ay kaç ödünç alındı?
			          SQL: SELECT COUNT(*) FROM loans WHERE loan_date >= DATE_FORMAT(CURDATE(), '%Y-%m-01')

			          Soru: Ödünç alınan kitapların yazarları kimler?
					  SQL: SELECT DISTINCT books.author_name FROM books JOIN loans ON loans.book_id = books.id

					  Soru: Şu an kimde hangi kitap var?
					  SQL: SELECT user.name, books.name FROM loans JOIN books ON loans.book_id = books.id JOIN user ON loans.user_id = user.id WHERE loans.return_date IS NULL

					  Soru: Toplam kaç adet kitap var?
				      SQL: SELECT SUM(book_count) FROM books

				      Soru: En az okunan kitaplar hangileri?
					  SQL: SELECT books.name, COUNT(loans.id) AS adet FROM books LEFT JOIN loans ON loans.book_id = books.id GROUP BY books.id, books.name ORDER BY adet ASC LIMIT 5

			          Soru: """;

	// Soruyu modele gönderir, modelin yzadığı SQL'i döndürür
	public static String sqlUret(String soru) throws Exception {

		JsonObject istekJson = new JsonObject();
		istekJson.addProperty("model", "qwen3:4b");
		istekJson.addProperty("prompt", TALIMAT + soru + "\nSQL");
		istekJson.addProperty("think", false);
		istekJson.addProperty("stream", false);
		istekJson.add("format", JsonParser.parseString("""
				{ "type": "object", "properties": { "sql": { "type": "string" } }, "required": ["sql"] }
				"""));
		istekJson.add("options", JsonParser.parseString("""
				{ "temperature": 0, "num_predict": 300 }
				"""));

		HttpRequest istek = HttpRequest.newBuilder().uri(URI.create("http://localhost:11434/api/generate"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(istekJson.toString())).build();

		HttpResponse<String> cevap = HttpClient.newHttpClient().send(istek, HttpResponse.BodyHandlers.ofString());

		JsonObject disPaket = JsonParser.parseString(cevap.body()).getAsJsonObject();

		if (disPaket.get("done_reason").getAsString().equals("length")) {
			return null;
		}

		String response = disPaket.get("response").getAsString();
		return JsonParser.parseString(response).getAsJsonObject().get("sql").getAsString();

	}

	public static String calistir(String sql) {
		String temiz = sql.trim();
		if (!temiz.toUpperCase().startsWith("SELECT")) {
			return "Güvenlik: Sadece SELECT sorguları çalıştırılır.";
		}

		try (Connection con = asistanBaglantisi(); Statement st = con.createStatement()) {
			st.setMaxRows(20);

			try (ResultSet rs = st.executeQuery(temiz)) {
				ResultSetMetaData bilgi = rs.getMetaData();
				StringBuilder sonuc = new StringBuilder();
				int satirSayisi = 0;

				while (rs.next()) {
					for (int i = 1; i <= bilgi.getColumnCount(); i++) {
						sonuc.append(bilgi.getColumnLabel(i)).append(": ").append(rs.getString(i)).append("  ");
					}
					sonuc.append("\n");
					satirSayisi++;
				}

				return satirSayisi == 0 ? "Sonuç bulunamadı." : sonuc.toString();
			}
		} catch (SQLException e) {
			return "Sorgu çalışmadı: " + e.getMessage();
		}
	}

	public static ArrayList<Istatistik> grafikVerisi(String sql) throws SQLException {
		ArrayList<Istatistik> liste = new ArrayList<Istatistik>();
		if (!sql.trim().toUpperCase().startsWith("SELECT")) {
			return liste;
		}

		try (Connection con = asistanBaglantisi(); Statement st = con.createStatement()) {
			st.setMaxRows(20);

			try (ResultSet rs = st.executeQuery(sql)) {
				if (rs.getMetaData().getColumnCount() != 2) {
					return liste;
				}
				while (rs.next()) {
					liste.add(new Istatistik(rs.getString(1), rs.getInt(2)));
				}
			}
		}
		return liste;
	}

	// asistanın (sadece okuyan) bağlantı bilgisi de db.properties'ten geliyor
	private static Connection asistanBaglantisi() throws SQLException {
		Properties ayar = new Properties();
		try (FileReader dosya = new FileReader("db.properties", StandardCharsets.UTF_8)) {
			ayar.load(dosya);
		} catch (IOException e) {
			throw new SQLException("db.properties okunamadı", e);
		}
		return DriverManager.getConnection(ayar.getProperty("asistan.url"), ayar.getProperty("asistan.kullanici"),
				ayar.getProperty("asistan.sifre"));
	}

	public static void main(String[] args) throws Exception {
		Scanner klavye = new Scanner(System.in);
		System.out.println("Sorunu yaz: ");
		String soru = klavye.nextLine();

		System.out.println("Düşünüyor...");
		String sql = sqlUret(soru);

		if (sql == null) {
			System.out.println("Cevap alınamadı, tekrar dene.");
			return;
		}

		System.out.println("SQL   : " + sql);
		System.out.println("Sonuç :");
		System.out.println(calistir(sql));

	}

}
