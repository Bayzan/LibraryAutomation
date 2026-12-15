package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import Helper.Helper;
import Model.Kitap;
import Model.Puan;

// Bir kitabın kapağını, bilgilerini ve özetini gösteren pencere
public class KitapDetayPenceresi extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);
	private static final Color ALTIN = new Color(255, 170, 0);

	private Kitap kitap;
	private int userId;
	private JLabel lblOrtalama;
	private JLabel[] yildizlar = new JLabel[5];

	public KitapDetayPenceresi(Window sahip, Kitap kitap, int userId) {
		super(sahip, kitap.getName(), Dialog.ModalityType.APPLICATION_MODAL);
		this.kitap = kitap;
		this.userId = userId;

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(560, 520);
		setLocationRelativeTo(sahip);

		JPanel icerik = new JPanel(new BorderLayout(0, 12));
		icerik.setBackground(ARKA_PLAN);
		icerik.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		setContentPane(icerik);

		// ÜST: solda kapak, sağında bilgiler
		JPanel ust = new JPanel(new BorderLayout(15, 0));
		ust.setOpaque(false);
		ust.add(kapakOlustur(kitap.getCoverImage()), BorderLayout.WEST);

		JPanel bilgi = new JPanel();
		bilgi.setLayout(new BoxLayout(bilgi, BoxLayout.Y_AXIS));
		bilgi.setOpaque(false);

		JLabel lblAd = new JLabel("<html><body style='width:280px'>" + kitap.getName() + "</body></html>");
		lblAd.setFont(new Font("Dialog", Font.BOLD, 18));
		bilgi.add(lblAd);
		bilgi.add(new JLabel("Yazar: " + kitap.getAuthorName()));
		bilgi.add(new JLabel("Yayınevi: " + kitap.getPubliser()));
		bilgi.add(new JLabel("Yıl: " + kitap.getPublishDate()));
		bilgi.add(new JLabel("Sayfa: " + kitap.getPageNumber()));
		bilgi.add(new JLabel("Kategori: " + kitap.getCategory()));
		bilgi.add(new JLabel("Dil: " + kitap.getLanguage()));
		lblOrtalama = new JLabel();
		lblOrtalama.setFont(new Font("Dialog", Font.BOLD, 14));
		bilgi.add(lblOrtalama);
		ortalamaYenile();
		ust.add(bilgi, BorderLayout.CENTER);
		icerik.add(ust, BorderLayout.NORTH);

		// ORTA: özet
		String ozet = Kitap.ozetGetir(kitap.getId());
		JTextArea txtOzet = new JTextArea(ozet.isEmpty() ? "Bu kitap için henüz özet eklenmemiş." : ozet);
		txtOzet.setEditable(false);
		txtOzet.setLineWrap(true);
		txtOzet.setWrapStyleWord(true);
		txtOzet.setFont(new Font("Dialog", Font.PLAIN, 14));
		txtOzet.setMargin(new java.awt.Insets(8, 8, 8, 8));
		txtOzet.setCaretPosition(0);

		JScrollPane kaydirma = new JScrollPane(txtOzet);
		kaydirma.setBorder(BorderFactory.createTitledBorder("Özet"));
		kaydirma.setOpaque(false);
		icerik.add(kaydirma, BorderLayout.CENTER);

		// ALT: kapat düğmesi
		JButton btnKapat = new JButton("Kapat");
		btnKapat.addActionListener(e -> dispose());
		JPanel alt = new JPanel(new BorderLayout());
		alt.setOpaque(false);
		alt.add(puanPaneliOlustur(), BorderLayout.WEST);
		alt.add(btnKapat, BorderLayout.EAST);
		icerik.add(alt, BorderLayout.SOUTH);
	}

	private JLabel kapakOlustur(String dosyaAdi) {
		JLabel lbl = new JLabel("KAPAK", SwingConstants.CENTER);
		lbl.setPreferredSize(new Dimension(140, 205));
		lbl.setOpaque(true);
		lbl.setBackground(Color.LIGHT_GRAY);

		URL yol = KitapDetayPenceresi.class.getResource("/Kapaklar/" + dosyaAdi);
		if (yol != null) {
			Image resim = new ImageIcon(yol).getImage().getScaledInstance(140, 205, Image.SCALE_SMOOTH);
			lbl.setText(null);
			lbl.setIcon(new ImageIcon(resim));
		}
		return lbl;
	}

	private void ortalamaYenile() {
		Puan.Ozet ozet = Puan.ozet(kitap.getId());
		if (ozet.oySayisi() == 0) {
			lblOrtalama.setText("Henüz puan yok");
		} else {
			lblOrtalama.setText(String.format("★ %.1f / 5 (%d oy)", ozet.ortalama(), ozet.oySayisi()));
		}
	}

	private JPanel puanPaneliOlustur() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		panel.setOpaque(false);
		panel.add(new JLabel("Puanınız:"));

		boolean verebilir = Puan.puanVerebilirMi(userId, kitap.getId());
		for (int i = 0; i < 5; i++) {
			int puan = i + 1;
			JLabel yildiz = new JLabel("★");
			yildiz.setFont(new Font("Dialog", Font.PLAIN, 26));
			yildizlar[i] = yildiz;
			if (verebilir) {
				yildiz.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				yildiz.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						puanla(puan);
					}
				});
			}
			panel.add(yildiz);
		}
		yildizlariBoya(Puan.kullanicininPuani(userId, kitap.getId()));

		if (!verebilir) {
			JLabel not = new JLabel("(Ödünç alınca puan verebilirsiniz)");
			not.setFont(new Font("Dialog", Font.ITALIC, 12));
			panel.add(not);
		}
		return panel;
	}

	private void puanla(int puan) {
		if (Puan.puanVer(userId, kitap.getId(), puan)) {
			yildizlariBoya(puan);
			ortalamaYenile();
		} else {
			Helper.showMsg("Puan kaydedilemedi");
		}
	}

	// ilk puan tane yılsız altın,diğerleri gri
	private void yildizlariBoya(int puan) {
		for (int i = 0; i < yildizlar.length; i++) {
			yildizlar[i].setForeground(i < puan ? ALTIN : Color.LIGHT_GRAY);
		}
	}
}
