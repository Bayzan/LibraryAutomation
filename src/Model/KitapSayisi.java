package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import Helper.DBConnection;

public record KitapSayisi(String kitap, int adet) {

	// en çok ödünç alınan 5 kitabı getirir
	public static ArrayList<KitapSayisi> enCokOdunc() {
		ArrayList<KitapSayisi> liste = new ArrayList<KitapSayisi>();
		DBConnection conn = new DBConnection();
		String sql = "SELECT B.name AS kitap, COUNT(*) AS adet " + " FROM loans AS L "
				+ " INNER JOIN books  AS B ON B.id = L.book_id " + " GROUP BY B.id , B.name "
				+ " ORDER BY adet DESC, B.name " + "LIMIT 5";
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				liste.add(new KitapSayisi(rs.getString("kitap"), rs.getInt("adet")));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

}
