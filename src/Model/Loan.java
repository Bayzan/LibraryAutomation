package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

import Helper.DBConnection;
import Helper.Helper;

public class Loan {

	public static boolean oduncAl(int userId, int bookId) {
		DBConnection conn = new DBConnection();
		Connection con = conn.connDb();
		try {
			con.setAutoCommit(false);

			// 1) stoğu bir azalt ama sadece stok 0'dan büyükse
			PreparedStatement stok = con
					.prepareStatement("UPDATE books SET book_count = book_count - 1 WHERE id = ? AND book_count > 0");
			stok.setInt(1, bookId);
			int etkilenen = stok.executeUpdate();
			if (etkilenen == 0) {
				con.rollback();
				return false;
			}

			// 2) Ödünç kaydını ekle
			PreparedStatement kayit = con.prepareStatement("INSERT INTO loans (book_id, user_id, loan_date, due_date)"
					+ " VALUES (?,?,CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH))");
			kayit.setInt(1, bookId);
			kayit.setInt(2, userId);
			kayit.executeUpdate();

			con.commit();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			try {
				con.rollback();
			} catch (SQLException e2) {
				e2.printStackTrace();
			}
			return false;
		}
	}

	public static int aktifOduncSayisi(int userId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con
						.prepareStatement("SELECT COUNT(*) FROM loans WHERE user_id = ? AND return_date IS NULL")) {
			ps.setInt(1, userId);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return -1;
		}
	}

	public static boolean zatenAldiMi(int userId, int bookId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(
						"SELECT COUNT(*) FROM loans WHERE user_id = ? AND book_id = ? AND return_date IS NULL")) {
			ps.setInt(1, userId);
			ps.setInt(2, bookId);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}

	}

	public static boolean KitapTeslimEt(Kitap kitap, int userID) {
		DBConnection conn = new DBConnection();
		Connection con = conn.connDb();
		try {
			con.setAutoCommit(false);
			PreparedStatement ps = con.prepareStatement("UPDATE loans SET return_date = CURDATE() WHERE book_id = ? AND user_id = ? AND return_date IS NULL");
			ps.setInt(1, kitap.getId());
			ps.setInt(2, userID);
			int control = ps.executeUpdate();
			if(control==0) {
				con.rollback();
				return false;
			}
			
			PreparedStatement ps2 = con.prepareStatement("UPDATE books SET book_count = book_count + 1 WHERE id = ?");
			ps2.setInt(1, kitap.getId());
			ps2.executeUpdate();
			
			con.commit();
			return true;
		}catch(SQLException e1) {
			e1.printStackTrace();
			try {
				con.rollback();
			}catch(SQLException e2) {
				e2.printStackTrace();
			}
			return false;
		}
	}

	public static ArrayList<Kitap> OduncKitaplariListele(int user_id) {
		ArrayList<Kitap> liste = new ArrayList<>();
		DBConnection conn = new DBConnection();
		Kitap kitap;
		String query = "SELECT B.*, L.loan_date ,L.due_date FROM books AS B INNER JOIN loans as L ON B.id=L.book_id WHERE L.user_id = ? AND L.return_date IS NULL";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(query)) {
			ps.setInt(1, user_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				kitap = new Kitap();
				kitap.setId(rs.getInt("id"));
				kitap.setPageNumber(rs.getInt("page_number"));
				kitap.setPublishDate(rs.getInt("publish_date"));
				kitap.setCount(rs.getInt("book_count"));
				kitap.setName(rs.getString("name"));
				kitap.setAuthorName(rs.getString("author_name"));
				kitap.setPublisher(rs.getString("publisher"));
				kitap.setCategory(rs.getString("category"));
				kitap.setLanguage(rs.getString("language"));
				kitap.setCoverImage(rs.getString("cover_image"));
				liste.add(kitap);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

}
