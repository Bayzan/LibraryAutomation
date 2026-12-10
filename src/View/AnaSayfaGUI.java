package View;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import Helper.DBConnection;
import Helper.Helper;
import Helper.YumusakButon;
import Model.Admin;
import Model.User;
import Model.Vatandas;

import java.awt.Color;
import java.awt.Font;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.awt.event.ActionEvent;

public class AnaSayfaGUI extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField fld_email;
	private JPasswordField fld_password;
	private DBConnection conn = new DBConnection();

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					AnaSayfaGUI frame = new AnaSayfaGUI();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public AnaSayfaGUI() {
		setFont(new Font("Dialog", Font.BOLD, 12));
		setTitle("Kütüphane Otomasyon Sistemi");
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 750, 520);
		setLocationRelativeTo(null);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(153, 153, 153));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		YumusakButon btn_menu = new YumusakButon("");
		btn_menu.setIcon(new ImageIcon(AnaSayfaGUI.class.getResource("menu3.png")));
		btn_menu.setBounds(26, 46, 51, 48);
		contentPane.add(btn_menu);

		KutuphaneHaritaPaneli harita = new KutuphaneHaritaPaneli();
		harita.setBounds(12, 135, 482, 330);
		contentPane.add(harita);

		JLabel lblNewLabel = new JLabel("E-mail");
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setFont(new Font("Dialog", Font.BOLD, 17));
		lblNewLabel.setBackground(Color.WHITE);
		lblNewLabel.setBounds(553, 151, 125, 37);
		contentPane.add(lblNewLabel);

		fld_email = new JTextField();
		fld_email.setBounds(523, 188, 188, 31);
		contentPane.add(fld_email);
		fld_email.setColumns(10);

		JLabel lblSifre = new JLabel("Sifre");
		lblSifre.setHorizontalAlignment(SwingConstants.CENTER);
		lblSifre.setFont(new Font("Dialog", Font.BOLD, 17));
		lblSifre.setBackground(Color.WHITE);
		lblSifre.setBounds(553, 231, 125, 37);
		contentPane.add(lblSifre);

		fld_password = new JPasswordField();
		fld_password.setBounds(523, 264, 194, 31);
		contentPane.add(fld_password);

		JButton btn_giris = new JButton("Giriş Yap");
		btn_giris.setBackground(new Color(51, 204, 102));
		btn_giris.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				if (fld_email.getText().length() == 0 || fld_password.getPassword().length == 0) {
					Helper.showMsg("fill");
					return;
				}

				User bulunan = User.girisYap(fld_email.getText(), new String(fld_password.getPassword()));

				if (bulunan == null) {
					Helper.showMsg("Girilen bilgilere ait bir kullanıcı bulunamadı!");
				} else if (bulunan.getType().equals("vatandas")) {
					Vatandas vatandas = new Vatandas();
					vatandas.setId(bulunan.getId());
					vatandas.setName(bulunan.getName());
					vatandas.setType(bulunan.getType());
					vatandas.setMail(bulunan.getMail());
					VatandasAnaSayfaGUI vANAGUI = new VatandasAnaSayfaGUI(vatandas);
					vANAGUI.setVisible(true);
					dispose();
				} else if (bulunan.getType().equals("yonetici")) {
					Admin admin = new Admin();
					admin.setId(bulunan.getId());
					admin.setName(bulunan.getName());
					admin.setType(bulunan.getType());
					admin.setMail(bulunan.getMail());
					YoneticiAnaSayfaGUI yANAGUI = new YoneticiAnaSayfaGUI(admin);
					yANAGUI.setVisible(true);
					dispose();
				}
			}
		});
		btn_giris.setFont(new Font("Dialog", Font.BOLD, 17));
		btn_giris.setBounds(544, 317, 153, 42);
		contentPane.add(btn_giris);

		JButton btn_giris_1 = new JButton("Kayıt Ol");
		btn_giris_1.setFont(new Font("Dialog", Font.BOLD, 15));
		btn_giris_1.setBounds(631, 403, 107, 32);
		btn_giris_1.addActionListener(e -> new KayitOlPenceresi(this).setVisible(true));
		contentPane.add(btn_giris_1);

		JLabel lblHesabnYoksaKayt = new JLabel("Hesabın Yoksa");
		lblHesabnYoksaKayt.setHorizontalAlignment(SwingConstants.CENTER);
		lblHesabnYoksaKayt.setFont(new Font("Dialog", Font.PLAIN, 14));
		lblHesabnYoksaKayt.setBackground(Color.WHITE);
		lblHesabnYoksaKayt.setBounds(512, 402, 118, 37);
		contentPane.add(lblHesabnYoksaKayt);

	}
}
