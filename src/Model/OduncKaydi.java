package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

import com.sun.net.httpserver.Authenticator.Result;

import Helper.DBConnection;

public record OduncKaydi(int id, String kullanici, String kitap, LocalDate alinma, LocalDate sonTarih,
		LocalDate teslim) {

	// teslim edilmemiş ve son tarihi geçmişse geciknistir
	public boolean gecikmisMi() {
		return teslim == null && sonTarih.isBefore(LocalDate.now());
	}

	public static final int GUNLUK_UCRET = 2;

	public int gecikmeGunu() {
		LocalDate bitis = (teslim == null) ? LocalDate.now() : teslim;
		long gun = ChronoUnit.DAYS.between(sonTarih, bitis);
		return (int) Math.max(0, gun);
	}

	public int ceza() {
		return gecikmeGunu() * GUNLUK_UCRET;
	}

	public String durum() {
		if (teslim != null) {
			return "Teslim edildi";
		}
		return gecikmisMi() ? "GECİKMİS" : "Ödünçte";
	}

	public static ArrayList<OduncKaydi> listele() {
		ArrayList<OduncKaydi> liste = new ArrayList<OduncKaydi>();
		DBConnection conn = new DBConnection();
		String sql = "SELECT L.id, U.name AS kullanici, B.name AS kitap, L.loan_date, L.due_date, L.return_date "
				+ "FROM loans AS L " + "INNER JOIN user AS U ON U.id = L.user_id "
				+ "INNER JOIN books AS B ON B.id = L.book_id " + "ORDER BY L.loan_date DESC, L.id DESC";
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				liste.add(new OduncKaydi(rs.getInt("id"), rs.getString("kullanici"), rs.getString("kitap"),
						rs.getObject("loan_date", LocalDate.class), rs.getObject("due_date", LocalDate.class),
						rs.getObject("return_date", LocalDate.class)));
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public static ArrayList<OduncKaydi> kullaniciyaGore(int userId) {
		ArrayList<OduncKaydi> liste = new ArrayList<OduncKaydi>();
		DBConnection conn = new DBConnection();
		String sql = "SELECT L.id, U.name AS kullanici, B.name AS kitap, L.loan_date, L.due_date, L.return_date "
				+ "FROM loans AS L INNER JOIN user AS U ON U.id = L.user_id "
				+ "INNER JOIN books AS B ON B.id = L.book_id " + "WHERE L.user_id = ? "
				+ "ORDER BY L.loan_date DESC, L.id DESC";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, userId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					liste.add(new OduncKaydi(rs.getInt("id"), rs.getString("kullanici"), rs.getString("kitap"),
							rs.getObject("loan_date", LocalDate.class), rs.getObject("due_date", LocalDate.class),
							rs.getObject("return_date", LocalDate.class)));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

}
