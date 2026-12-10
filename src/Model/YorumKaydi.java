package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

import Helper.DBConnection;

public record YorumKaydi(int id, String kullanici, String kitap, String metin, LocalDateTime tarih) {

	// bütün yorumları, yazan kişi ve kitap adlarıyla birlikte getirir
	public static ArrayList<YorumKaydi> listele() {
		ArrayList<YorumKaydi> liste = new ArrayList<YorumKaydi>();
		DBConnection conn = new DBConnection();
		String sql = "SELECT C.id, U.name AS kullanici, B.name AS kitap, C.comment_text, C.created_at "
				+ "FROM comments AS C " + "INNER JOIN user AS U ON U.id = C.user_id "
				+ "INNER JOIN books AS B ON B.id = C.book_id " + "ORDER BY C.created_at DESC, C.id DESC";
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				liste.add(new YorumKaydi(rs.getInt("id"), rs.getString("kullanici"), rs.getString("kitap"),
						rs.getString("comment_text"), rs.getTimestamp("created_at").toLocalDateTime()));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

	// verilen id'li yorumu siler, silindiyse true döner
	public static boolean sil(int yorumId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement("DELETE FROM comments WHERE id = ?")) {
			ps.setInt(1, yorumId);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

}
