package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import Helper.DBConnection;

public class Kitap {
	private int id, pageNumber, publishDate, count;
	private String name, authorName, category, language, coverImage, publisher;

	public Kitap(int id, int pageNumber, int publishDate, int count, String name, String authorName, String category,
			String language, String coverImage, String publisher) {
		super();
		this.id = id;
		this.pageNumber = pageNumber;
		this.publishDate = publishDate;
		this.count = count;
		this.name = name;
		this.authorName = authorName;
		this.category = category;
		this.language = language;
		this.coverImage = coverImage;
		this.publisher = publisher;
	}

	public Kitap() {

	}

	// Bu kitabın bilgilerini veritabanında (id'si aynı olan satıra) yazar
	public boolean guncelle() {
		String sql = "UPDATE books SET name = ?, author_name = ?, publisher = ?,page_number = ?, publish_date = ?, book_count = ?, category = ?, language = ?, cover_image = ? WHERE id = ?";
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, name);
			ps.setString(2, authorName);
			ps.setString(3, publisher);
			ps.setInt(4, pageNumber);
			ps.setInt(5, publishDate);
			ps.setInt(6, count);
			ps.setString(7, category);
			ps.setString(8, language);
			ps.setString(9, coverImage);
			ps.setInt(10, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e1) {
			e1.printStackTrace();
			return false;
		}
	}

	public static ArrayList<Kitap> getKitapList() {
		ArrayList<Kitap> liste = new ArrayList<>();
		DBConnection conn = new DBConnection();
		Kitap kitap = null;
		Connection con = conn.connDb();
		try {
			Statement st = con.createStatement();
			ResultSet rs = st.executeQuery(
					"SELECT id,page_number,publish_date,book_count,name,author_name,publisher, category, language, cover_image FROM books");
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

	public static ArrayList<Kitap> arananKitapList(String kitap_name) {
		ArrayList<Kitap> liste = new ArrayList<>();
		Kitap kitap = null;
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement("SELECT * FROM books WHERE name LIKE ?")) {
			ps.setString(1, "%" + kitap_name + "%");
			try (ResultSet rs = ps.executeQuery()) {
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
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public static void main(String[] args) {
		for (Kitap k : filtreliKitapList("", null, null)) {
			System.out.println(k.getName() + " | " + k.getCategory() + " | " + k.getLanguage());
		}
		System.out.println("----");
		for (Kitap k : filtreliKitapList("", "Roman", "İngilizce")) {
			System.out.println(k.getName() + " | " + k.getCategory() + " | " + k.getLanguage());
		}
	}

	public static ArrayList<Kitap> filtreliKitapList(String kitap_name, String kategori, String dil) {
		ArrayList<Kitap> liste = new ArrayList<>();
		Kitap kitap = null;
		DBConnection conn = new DBConnection();
		// aranan yazı kitap adında YA DA yazar adında geçebilir
		String sql = "SELECT * FROM books WHERE (name LIKE ? OR author_name LIKE ?) AND (? IS NULL OR category = ?) AND (? IS NULL OR language = ?)";
		try (Connection con = conn.connDb(); PreparedStatement ps = con.prepareStatement(sql)) {
			String aranan = "%" + kitap_name.trim() + "%";
			ps.setString(1, aranan);
			ps.setString(2, aranan);
			ps.setString(3, kategori);
			ps.setString(4, kategori);
			ps.setString(5, dil);
			ps.setString(6, dil);
			try (ResultSet rs = ps.executeQuery()) {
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

			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public static ArrayList<String> KitapKategorileriListesi() {
		ArrayList<String> liste = new ArrayList<>();
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery("SELECT DISTINCT category FROM books")) {
			while (rs.next()) {
				liste.add(rs.getString(1));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		System.out.println(liste);
		return liste;
	}

	public static ArrayList<String> KitapDilListesi() {
		ArrayList<String> liste = new ArrayList<>();
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery("SELECT DISTINCT language FROM books")) {
			while (rs.next()) {
				liste.add(rs.getString(1));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		System.out.println(liste);
		return liste;
	}

	public boolean ekle() {
		String sql = "INSERT INTO books (name, author_name, publisher, page_number, publish_date, book_count, category, language, cover_image) VALUES (?,?,?,?,?,?,?,?,?)";
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, name);
			ps.setString(2, authorName);
			ps.setString(3, publisher);
			ps.setInt(4, pageNumber);
			ps.setInt(5, publishDate);
			ps.setInt(6, count);
			ps.setString(7, category);
			ps.setString(8, language);
			ps.setString(9, coverImage);
			if (ps.executeUpdate() == 0) {
				return false;
			}
			// veritabanının verdiği yeni id'yi al (özeti kaydederken lazım)
			try (ResultSet anahtar = ps.getGeneratedKeys()) {
				if (anahtar.next()) {
					id = anahtar.getInt(1);
				}
			}
			return true;
		} catch (SQLException e1) {
			e1.printStackTrace();
			return false;
		}
	}

	// id'si verilen kitabın özetini getirir, özet yoksa boş yazı döner
	public static String ozetGetir(int kitapId) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement("SELECT ozet FROM books WHERE id = ?")) {
			ps.setInt(1, kitapId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next() && rs.getString("ozet") != null) {
					return rs.getString("ozet");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return "";
	}

	// id'si verilen kitabın özetini yazar
	public static boolean ozetKaydet(int kitapId, String ozet) {
		DBConnection conn = new DBConnection();
		try (Connection con = conn.connDb();
				PreparedStatement ps = con.prepareStatement("UPDATE books SET ozet = ? WHERE id = ?")) {
			ps.setString(1, ozet.isEmpty() ? null : ozet);
			ps.setInt(2, kitapId);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public String getPubliser() {
		return publisher;
	}

	public void setPublisher(String publisher) {
		this.publisher = publisher;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getPageNumber() {
		return pageNumber;
	}

	public void setPageNumber(int pageNumber) {
		this.pageNumber = pageNumber;
	}

	public int getPublishDate() {
		return publishDate;
	}

	public void setPublishDate(int publishDate) {
		this.publishDate = publishDate;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAuthorName() {
		return authorName;
	}

	public void setAuthorName(String authorName) {
		this.authorName = authorName;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getCoverImage() {
		return coverImage;
	}

	public void setCoverImage(String coverImage) {
		this.coverImage = coverImage;
	}

}
