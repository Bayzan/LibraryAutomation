package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import Helper.DBConnection;

public class Puan {

	// bir kitabın ortalaması ve kaç kişinin oy verdiği
	public record Ozet(double ortalama, int oySayisi) {
	}

	// kullanıcı bu kitaba puan verebilir mi (ödünç almış olmalı)
	public static boolean puanVerebilirMi(int userId, int bookId) {
		return Comment.yorumYazabilirMi(userId, bookId);
	}

	// ilk kez verir, daha önce vermişse puanı günceller
	public static boolean puanVer(int userId, int bookId, int puan) {
		if (puan < 1 || puan > 5) {
			return false;
		}
		String sql = "INSERT INTO ratings (book_id, user_id, puan) VALUES (?,?,?) "
				+ "ON DUPLICATE KEY UPDATE puan = VALUES(puan), created_at = CURRENT_TIMESTAMP";
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, bookId);
			ps.setInt(2, userId);
			ps.setInt(3, puan);
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	// kullanıcının bu kitaba verdiği puan, vermediyse 0
	public static int kullanicininPuani(int userId, int bookId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con
						.prepareStatement("SELECT puan FROM ratings WHERE user_id = ? AND book_id = ?")) {
			ps.setInt(1, userId);
			ps.setInt(2, bookId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("puan");
				}
				return 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return 0;
		}
	}

	public static Ozet ozet(int bookId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con
						.prepareStatement("SELECT COALESCE(AVG(puan), 0), COUNT(*) FROM ratings WHERE book_id = ?")) {
			ps.setInt(1, bookId);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return new Ozet(rs.getDouble(1), rs.getInt(2));
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return new Ozet(0, 0);
		}
	}
}
