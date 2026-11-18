package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import Helper.DBConnection;

public class Vatandas extends User {

	public Vatandas() {
		super();

	}

	public Vatandas(int id, String name, String mail, String type, String password) {
		super(id, name, mail, type, password);

	}

}
