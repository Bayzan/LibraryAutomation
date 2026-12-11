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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import Helper.Helper;
import Model.Kitap;

public class KitapDuzenlePenceresi extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);

	private Kitap kitap;
	private boolean kaydedildi = false;
	private boolean yeniMi;

	private JTextField txtAd, txtYazar, txtYayinevi, txtYil, txtSayfa, txtKategori, txtDil, txtStok, txtKapak;
	private JTextArea txtOzet;

	public KitapDuzenlePenceresi(Window sahip, Kitap kitap) {
		super(sahip, kitap.getId() == 0 ? "Yeni Kitap" : "Kitap Düzenle", Dialog.ModalityType.APPLICATION_MODAL);
		this.kitap = kitap;
		this.yeniMi = kitap.getId() == 0;

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(500, 640);
		setResizable(false);
		setLocationRelativeTo(sahip);

		JPanel icerik = new JPanel(new BorderLayout(0, 10));
		icerik.setBackground(ARKA_PLAN);
		icerik.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		setContentPane(icerik);

		// Orta: etiket + kutu çiftleri (2sütunlu ızgara)
		JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
		form.setOpaque(false);
		txtAd = alanEkle(form, "Ad", kitap.getName());
		txtYazar = alanEkle(form, "Yazar", kitap.getAuthorName());
		txtYayinevi = alanEkle(form, "Yayınevi", kitap.getPubliser());
		txtYil = alanEkle(form, "Yıl", yeniMi ? "" : String.valueOf(kitap.getPublishDate()));
		txtSayfa = alanEkle(form, "Sayfa sayısı", yeniMi ? "" : String.valueOf(kitap.getPageNumber()));
		txtKategori = alanEkle(form, "Kategori", kitap.getCategory());
		txtDil = alanEkle(form, "Dil", kitap.getLanguage());
		txtStok = alanEkle(form, "Stok", yeniMi ? "" : String.valueOf(kitap.getCount()));
		txtKapak = alanEkle(form, "Kapak dosya adı", kitap.getCoverImage());

		// Özet çok satırlı olduğu için formun altında ayrı bir kutuda
		txtOzet = new JTextArea(yeniMi ? "" : Kitap.ozetGetir(kitap.getId()));
		txtOzet.setLineWrap(true);
		txtOzet.setWrapStyleWord(true);
		txtOzet.setCaretPosition(0);
		JScrollPane ozetKaydirma = new JScrollPane(txtOzet);
		ozetKaydirma.setBorder(BorderFactory.createTitledBorder("Özet"));
		ozetKaydirma.setOpaque(false);

		JPanel orta = new JPanel(new BorderLayout(0, 8));
		orta.setOpaque(false);
		orta.add(form, BorderLayout.NORTH);
		orta.add(ozetKaydirma, BorderLayout.CENTER);
		icerik.add(orta, BorderLayout.CENTER);

		// ALT : stok uyarısı ve dugmeler
		JButton btnKaydet = new JButton("Kaydet");
		btnKaydet.addActionListener(e -> kaydet());
		;
		JButton btnIptal = new JButton("İptal");
		btnIptal.addActionListener(e -> dispose());

		JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		butonlar.setOpaque(false);
		butonlar.add(btnKaydet);
		butonlar.add(btnIptal);

		JPanel alt = new JPanel(new BorderLayout(0, 6));
		alt.setOpaque(false);
		alt.add(new JLabel("Stok: şu an raftaki adet (ödünç verilenler düşürülmüştür)"), BorderLayout.NORTH);
		alt.add(butonlar, BorderLayout.SOUTH);
		icerik.add(alt, BorderLayout.SOUTH);
	}

	// Forma bir "etiket + yazı kutusu" satırı ekler, kutuyu geri çevirir
	private JTextField alanEkle(JPanel form, String etiket, String deger) {
		form.add(new JLabel(etiket));
		JTextField alan = new JTextField(deger == null ? "" : deger);
		form.add(alan);
		return alan;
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
		String yazar = txtYazar.getText().trim();
		String yayinevi = txtYayinevi.getText().trim();
		String kategori = txtKategori.getText().trim();
		String dil = txtDil.getText().trim();
		String kapak = txtKapak.getText().trim();

		if (ad.isEmpty() || yazar.isEmpty() || yayinevi.isEmpty() || kategori.isEmpty() || dil.isEmpty()) {
			uyar("Kapak dışındaki tüm alanları doldurunuz.");
			return;
		}
		if (ad.length() > 150 || yazar.length() > 150) {
			uyar("Ad ve yazar en fazla 150 karakter olabilir.");
			return;
		}
		if (yayinevi.length() > 100) {
			uyar("Yayınevi en fazla 100 karakter olabilir.");
			return;
		}
		if (kategori.length() > 50) {
			uyar("Kategori en fazla 50 karakter olabilir.");
			return;
		}
		if (dil.length() > 30) {
			uyar("Dil en fazla 30 karakter olabilir.");
			return;
		}
		if (kapak.length() > 255) {
			uyar("Kapak dosya adı en fazla 255 karakter olabilir.");
			return;
		}

		int yil, sayfa, stok;
		try {
			yil = Integer.parseInt(txtYil.getText().trim());
			sayfa = Integer.parseInt(txtSayfa.getText().trim());
			stok = Integer.parseInt(txtStok.getText().trim());
		} catch (NumberFormatException e) {
			uyar("Yıl, sayfa sayısı ve stok sayı olmalıdır.");
			return;
		}
		if (yil < 1 || yil > 2100) {
			uyar("Yıl 1 ile 2100 arasında olmalıdır.");
			return;
		}
		if (sayfa < 1) {
			uyar("Sayfa sayısı en az 1 olmalıdır.");
			return;
		}
		if (stok < 0) {
			uyar("Stok negatif olamaz.");
			return;
		}

		String ozet = txtOzet.getText().trim();
		if (ozet.length() > 3000) {
			uyar("Özet en fazla 3000 karakter olabilir.");
			return;
		}

		// Kapak boş bırakılırsa veritabanına "yok" (null) yazılır
		String kapakDegeri = kapak.isEmpty() ? null : kapak;

		// Eski kitaba dokunmuyoruz: yeni değerlerle yeni bir Kitap kuruyoruz
		Kitap yeni = new Kitap(kitap.getId(), sayfa, yil, stok, ad, yazar, kategori, dil, kapakDegeri, yayinevi);
		boolean basarili = yeniMi ? yeni.ekle() : yeni.guncelle();
		if (basarili) {
			kaydedildi = true;
			if (!Kitap.ozetKaydet(yeni.getId(), ozet)) {
				uyar("Kitap kaydedildi ama özet kaydedilemedi.");
			} else {
				uyar(yeniMi ? "Kitap eklendi." : "Kitap güncellendi.");
			}
			dispose();
		} else {
			uyar("Kitap güncellenemedi.");
		}

	}

}
