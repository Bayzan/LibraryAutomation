package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import Helper.DBConnection;

public class Comment {

	private String yazar;
	private String metin;
	private String tarih;

	public Comment(String yazar, String metin, String tarih) {
		this.yazar = yazar;
		this.metin = metin;
		this.tarih = tarih;
	}

	public String getYazar() {
		return yazar;
	}

	public String getMetin() {
		return metin;
	}

	public String getTarih() {
		return tarih;
	}

	public static String kisaIsim(String tamAd) {
		if (tamAd == null || tamAd.isBlank()) {
			return "bilinmeyen";
		}
		String[] parcalar = tamAd.trim().split("\\s+");
		if (parcalar.length == 1) {
			return parcalar[0];
		}
		String ilk = parcalar[0];
		String sonKelime = parcalar[parcalar.length - 1];
		String bas = sonKelime.substring(0, 1).toUpperCase(Locale.forLanguageTag("tr"));
		return ilk + " " + bas + ".";
	}

	public static ArrayList<Comment> yorumlariGetir(int bookId) {
		ArrayList<Comment> liste = new ArrayList<Comment>();
		DBConnection conn = new DBConnection();
		String query = "SELECT C.comment_text, C.created_at, U.name FROM comments as C INNER JOIN user AS U ON C.user_id = U.id WHERE C.book_id = ? ORDER BY C.created_at DESC";
		DateTimeFormatter bicim = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(query)) {
			ps.setInt(1, bookId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					String yazar = kisaIsim(rs.getString("name"));
					String metin = rs.getString("comment_text");
					String tarih = rs.getTimestamp("created_at").toLocalDateTime().format(bicim);
					liste.add(new Comment(yazar, metin, tarih));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public static boolean yorumYazabilirMi(int userId, int bookId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con
						.prepareStatement("SELECT COUNT(*) FROM loans WHERE book_id = ? AND user_id = ?")) {
			ps.setInt(1, bookId);
			ps.setInt(2, userId);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1) > 0;

			}
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public static String kullanicininYorumu(int userId, int bookId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con
						.prepareStatement("SELECT comment_text FROM comments WHERE user_id = ? AND book_id = ?")) {
			ps.setInt(1, userId);
			ps.setInt(2, bookId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getString("comment_text");
				}
				return null;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static boolean yorumKaydet(int userId, int bookId, String metin) {
		if (metin == null) {
			return false;
		}
		String temiz = metin.trim();
		if (temiz.isEmpty() || temiz.length() > 1000) {
			return false;
		}
		if (!yorumYazabilirMi(userId, bookId)) {
			return false;
		}
		DBConnection conn = new DBConnection();
		String sql = "INSERT INTO comments (book_id, user_id, comment_text) VALUES (?,?,?) ON DUPLICATE KEY UPDATE comment_text = VALUES(comment_text), created_at = CURRENT_TIMESTAMP";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, bookId);
			ps.setInt(2, userId);
			ps.setString(3, temiz);
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}

	}

}
