package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import Helper.Helper;
import Model.User;

public class KayitOlPenceresi extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);

	private JTextField txtAd, txtMail;
	private JPasswordField txtSifre, txtSifreTekrar;

	public KayitOlPenceresi(Window sahip) {
		super(sahip, "Kayıt Ol", Dialog.ModalityType.APPLICATION_MODAL);

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(420, 250);
		setResizable(false);
		setLocationRelativeTo(sahip);

		JPanel icerik = new JPanel(new BorderLayout(0, 10));
		icerik.setBackground(ARKA_PLAN);
		icerik.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		setContentPane(icerik);

		JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
		form.setOpaque(false);

		txtAd = new JTextField();
		txtMail = new JTextField();
		txtSifre = new JPasswordField();
		txtSifreTekrar = new JPasswordField();

		form.add(new JLabel("Ad Soyad"));
		form.add(txtAd);
		form.add(new JLabel("E-posta"));
		form.add(txtMail);
		form.add(new JLabel("Şifre"));
		form.add(txtSifre);
		form.add(new JLabel("Şifre (tekrar)"));
		form.add(txtSifreTekrar);
		icerik.add(form, BorderLayout.CENTER);

		JButton btnKaydet = new JButton("Kayıt Ol");
		btnKaydet.addActionListener(e -> kayitOl());
		JButton btnIptal = new JButton("İptal");
		btnIptal.addActionListener(e -> dispose());

		JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		butonlar.setOpaque(false);
		butonlar.add(btnKaydet);
		butonlar.add(btnIptal);
		icerik.add(butonlar, BorderLayout.SOUTH);
	}

	private void kayitOl() {
		String ad = txtAd.getText().trim();
		String mail = txtMail.getText().trim();
		String sifre = new String(txtSifre.getPassword());
		String tekrar = new String(txtSifreTekrar.getPassword());

		if (ad.isEmpty() || mail.isEmpty() || sifre.isEmpty() || tekrar.isEmpty()) {
			Helper.showMsg("fill");
			return;
		}
		if (ad.length() > 100 || mail.length() > 100) {
			Helper.showMsg("Ad ve e-posta en fazla 100 karakter olabilir.");
			return;
		}
		if (sifre.length() < 4) {
			Helper.showMsg("Şifre en az 4 karakter olmalıdır.");
			return;
		}
		if (!sifre.equals(tekrar)) {
			Helper.showMsg("Şifreler aynı değil.");
			return;
		}

		// buradan kayıt olan herkes vatandaş olur
		if (User.ekle(ad, mail, sifre, "vatandas")) {
			Helper.showMsg("Kaydınız oluşturuldu. Giriş yapabilirsiniz.");
			dispose();
		} else {
			Helper.showMsg("error");
		}
	}
}
