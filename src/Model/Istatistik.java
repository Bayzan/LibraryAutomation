package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import Helper.DBConnection;

// bir grafik ya da kart için "isim - sayı" çifti
public record Istatistik(String etiket, int adet) {

	private static ArrayList<Istatistik> sorgula(String sql) {
		ArrayList<Istatistik> liste = new ArrayList<Istatistik>();
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				liste.add(new Istatistik(rs.getString(1), rs.getInt(2)));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public static ArrayList<Istatistik> kartlar() {
		return sorgula("SELECT 'Kitap çeşidi' , COUNT(*) FROM books "
				+ "UNION ALL SELECT 'Aktif üye', COUNT(*) FROM user WHERE type = 'vatandas' AND aktif = 1 "
				+ "UNION ALL SELECT 'Ödünçte', COUNT(*) FROM loans WHERE return_date IS NULL "
				+ "UNION ALL SELECT 'Gecikmiş', COUNT(*) FROM loans WHERE return_date IS NULL AND due_date < CURDATE()");
	}

	public static ArrayList<Istatistik> enCokAlinanlar() {
		return sorgula("SELECT B.name, COUNT(*) AS adet FROM loans AS L INNER JOIN books AS B ON B.id = L.book_id "
				+ "GROUP BY B.id, B.name ORDER BY adet DESC, B.name LIMIT 5");
	}

	public static ArrayList<Istatistik> kategoriler() {
		return sorgula("SELECT B.category, COUNT(*) AS adet FROM loans AS L INNER JOIN books AS B ON B.id = L.book_id "
				+ "GROUP BY B.category ORDER BY adet DESC");
	}

	// son 6 ayın her biri için kaç ödünç verildi
	public static ArrayList<Istatistik> aylikOdunc() {
		return aylik("loan_date");
	}

	// son 6 ayın her biri için kaç kitap geri geldi
	public static ArrayList<Istatistik> aylikIade() {
		return aylik("return_date");
	}

	// sutun adını biz veriyoruz (kullanıcıdan gelmiyor), o yüzden yazıya eklemek
	// güvenli
	private static ArrayList<Istatistik> aylik(String sutun) {
		return sorgula("SELECT DATE_FORMAT(" + sutun + ", '%Y-%m') AS ay, COUNT(*) FROM loans " + "WHERE " + sutun
				+ " >= DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 MONTH), '%Y-%m-01') " + "GROUP BY ay ORDER BY ay");
	}

}
