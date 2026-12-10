package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import Helper.Helper;
import Model.User;

public class KullaniciEklePenceresi extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);

	private boolean kaydedildi = false;

	private JTextField txtAd, txtMail;
	private JPasswordField txtSifre;
	private JComboBox<String> cmbTur;

	public KullaniciEklePenceresi(Window sahip) {
		super(sahip, "Yeni Kullanıcı", Dialog.DEFAULT_MODALITY_TYPE.APPLICATION_MODAL);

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
		cmbTur = new JComboBox<String>(new String[] { "vatandas", "yonetici" });

		form.add(new JLabel("Ad"));
		form.add(txtAd);
		form.add(new JLabel("E-posta"));
		form.add(txtMail);
		form.add(new JLabel("Şifre"));
		form.add(txtSifre);
		form.add(new JLabel("Tür"));
		form.add(cmbTur);
		icerik.add(form, BorderLayout.CENTER);

		JButton btnKaydet = new JButton("Kaydet");
		btnKaydet.addActionListener(e -> kaydet());
		JButton btnIptal = new JButton("İptal");
		btnIptal.addActionListener(e -> dispose());

		JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		butonlar.setOpaque(false);
		butonlar.add(btnKaydet);
		butonlar.add(btnIptal);
		icerik.add(butonlar, BorderLayout.SOUTH);

	}

	public boolean kaydedildiMi() {
		return kaydedildi;
	}

	private void uyar(String mesaj) {
		Helper.optionPaneChangeButtonText();
		JOptionPane.showMessageDialog(this, mesaj, "Mesaj", JOptionPane.INFORMATION_MESSAGE);
	}

	private void kaydet() {
		String ad = txtAd.getText().trim();
		String mail = txtMail.getText().trim();
		String sifre = new String(txtSifre.getPassword());
		String tur = (String) cmbTur.getSelectedItem();

		if (ad.isEmpty() || mail.isEmpty() || sifre.isEmpty()) {
			uyar("Tüm alanları doldurunuz");
			return;
		}
		if (ad.length() > 100 || mail.length() > 100) {
			uyar("Ad ve e-posta en fazla 100 karakter olabilir.");
			return;
		}
		if (sifre.length() < 4) {
			uyar("Şifre en az 4 karakter olmalıdır.");
			return;
		}

		if (User.ekle(ad, mail, sifre, tur)) {
			kaydedildi = true;
			uyar("Kullanıcı eklendi.");
			dispose();
		} else {
			uyar("Kullanıcı eklenemedi.");
		}
	}

}
