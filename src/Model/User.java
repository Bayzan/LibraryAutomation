package Model;

import java.beans.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import Helper.DBConnection;

public class User {

	private int id;
	private String name, mail, type, password;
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
