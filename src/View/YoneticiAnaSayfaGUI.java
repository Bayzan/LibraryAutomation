package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import Model.Admin;

public class YoneticiAnaSayfaGUI extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);

	public YoneticiAnaSayfaGUI(Admin admin) {
		setTitle("Kütüphane Yönetim Sistemi - Yönetici Paneli");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1143, 691);
		setLocationRelativeTo(null);

		JPanel icerik = new JPanel(new BorderLayout(0, 10));
		icerik.setBackground(ARKA_PLAN);
		icerik.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		setContentPane(icerik);

		// UST: karşılama yazısı (solda) ve ÇIkış düğmesi (sağda)
		JPanel ust = new JPanel(new BorderLayout());
		ust.setOpaque(false);

		JLabel lblHosgeldin = new JLabel("Hoş geldiniz sayın " + admin.getName() + " (Yönetici)");
		lblHosgeldin.setFont(new Font("Dialog", Font.BOLD, 16));
		ust.add(lblHosgeldin, BorderLayout.WEST);

		JButton btnCikis = new JButton("Çıkış");
		btnCikis.addActionListener(e -> cikis());
		ust.add(btnCikis, BorderLayout.EAST);

		icerik.add(ust, BorderLayout.NORTH);

		// orta : sekmeler
		JTabbedPane sekmeler = new JTabbedPane(JTabbedPane.TOP);
		sekmeler.addTab("Kitaplar", new KitaplarSekmesi());
		sekmeler.addTab("Kullanıcılar", new KullanicilarSekmesi(admin.getId()));
		sekmeler.addTab("Ödünç Takibi", new OduncSekmesi());
		sekmeler.addTab("Yorumlar", new YorumlarSekmesi());
		sekmeler.addTab("İstatistikler", new IstatistiklerSekmesi());
		sekmeler.addTab("Asistan", new AsistanSekmesi());
		icerik.add(sekmeler, BorderLayout.CENTER);
	}

	private JPanel bosSekme(String yazi) {
		JPanel panel = new JPanel(new BorderLayout());
		panel.add(new JLabel(yazi, SwingConstants.CENTER), BorderLayout.CENTER);
		return panel;
	}

	private void cikis() {
		dispose();
		AnaSayfaGUI giris = new AnaSayfaGUI();
		giris.setVisible(true);
	}
}
