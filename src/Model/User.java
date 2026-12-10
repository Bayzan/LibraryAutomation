package Model;

import java.beans.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import Helper.DBConnection;
import Helper.SifreHash;

public class User {

	private int id;
	private String name, mail, type, password;
	private boolean aktif;
	DBConnection conn = new DBConnection();
	Statement st = null;
	ResultSet rs = null;
	PreparedStatement preparedStatement = null;

	public User(int id, String name, String mail, String type, String password) {
		super();
		this.id = id;
		this.name = name;
		this.mail = mail;
		this.type = type;
		this.password = password;
	}

	public User() {
	}

	// Bütün kullanıcıları getiri. şifreyi bilerek çekmiyoruz
	public static ArrayList<User> getKullaniciListe() {
		ArrayList<User> liste = new ArrayList<>();
		DBConnection conn = new DBConnection();
		String sql = "SELECT id, name, mail, type, aktif FROM user ORDER BY id";
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				User u = new User();
				u.setId(rs.getInt("id"));
				u.setName(rs.getString("name"));
				u.setMail(rs.getString("mail"));
				u.setType(rs.getString("type"));
				u.setAktif(rs.getBoolean("aktif"));
				liste.add(u);
			}
		} catch (SQLException e1) {
			e1.printStackTrace();
		}
		return liste;
	}

	// id'si verilen kullanıcıyı aktif ya da pasif yapar (satır silinmez)
	public static boolean aktiflikDegistir(int id, boolean aktif) {
		DBConnection conn = new DBConnection();
		String sql = "UPDATE user SET aktif = ? WHERE id = ?";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setBoolean(1, aktif);
			ps.setInt(2, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e1) {
			e1.printStackTrace();
			return false;
		}
	}

	public boolean isAktif() {
		return aktif;
	}

	public void setAktif(boolean aktif) {
		this.aktif = aktif;
	}

	public static User girisYap(String mail, String sifre) {
		DBConnection conn = new DBConnection();
		String sql = "SELECT id, name, mail, type, password FROM user WHERE mail = ? AND aktif = 1 ORDER BY id";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, mail);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					if (SifreHash.dogrula(sifre, rs.getString("password"))) {
						User u = new User();
						u.setId(rs.getInt("id"));
						u.setName(rs.getString("name"));
						u.setMail(rs.getString("mail"));
						u.setType(rs.getString("type"));
						return u;
					}
				}

			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	// yeni kullanıcı ekler, Şifre veritabanında HASH'lenmiş yazılır.
	public static boolean ekle(String ad, String mail, String sifre, String tur) {
		DBConnection conn = new DBConnection();
		String sql = "INSERT INTO user (name, mail, password, type) VALUES (?, ?, ?, ?)";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, ad);
			ps.setString(2, mail);
			ps.setString(3, SifreHash.hashle(sifre));
			ps.setString(4, tur);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMail() {
		return mail;
	}

	public void setMail(String mail) {
		this.mail = mail;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
