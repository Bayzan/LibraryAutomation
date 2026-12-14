package Helper;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

	Connection c = null;

	public DBConnection() {
	}

	public Connection connDb() {
		// bağlantı bilgisi koddan değil, GitHub'a gitmeyen db.properties dosyasından
		// okunuyor
		try (FileReader dosya = new FileReader("db.properties", StandardCharsets.UTF_8)) {
			Properties ayar = new Properties();
			ayar.load(dosya);
			this.c = DriverManager.getConnection(ayar.getProperty("url"));
		} catch (IOException | SQLException e) {
			e.printStackTrace();
		}
		return c;
	}

}