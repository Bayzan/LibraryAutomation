package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.util.function.Consumer;

import Model.Kitap;

public class KitapKarti extends JPanel {
	private Kitap kitap;
	private JPanel butonPaneli;
	private int userId;

	public KitapKarti(Kitap kitap, Consumer<Kitap> islem) {
		this(kitap, islem, "Ödünç Al", kitap.getCount() > 0);
	}

	public KitapKarti(Kitap kitap, Consumer<Kitap> islem, String dugmeYazisi, boolean dugmeAktif) {
		setLayout(new BorderLayout(15, 0));
		this.kitap = kitap;
		setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));
		setPreferredSize(new Dimension(800, 150));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

		// SOL: Kapak resmi
		add(kapakEtiketiOlustur(kitap.getCoverImage()), BorderLayout.WEST);

		// Orta : yazılar alt alta
		JPanel bilgi = new JPanel();
		bilgi.setLayout(new BoxLayout(bilgi, BoxLayout.Y_AXIS));
		bilgi.setOpaque(false);

		JLabel lblAd = new JLabel(kitap.getName());
		lblAd.setFont(new Font("Dialog", Font.BOLD, 16));
		bilgi.add(lblAd);
		bilgi.add(new JLabel(kitap.getAuthorName()));
		bilgi.add(new JLabel(
				kitap.getPubliser() + " • " + kitap.getPublishDate() + " • " + kitap.getPageNumber() + " sayfa"));
		bilgi.add(new JLabel(kitap.getCategory() + " • " + kitap.getLanguage()));
		bilgi.add(new JLabel("Stok: " + kitap.getCount()));
		add(bilgi, BorderLayout.CENTER);

		// SAĞ: buton
		JButton btnOdunc = new JButton(dugmeYazisi);
		btnOdunc.addActionListener(e -> islem.accept(kitap));
		btnOdunc.setEnabled(dugmeAktif);

		butonPaneli = new JPanel(new GridLayout(0, 1, 0, 8));
		butonPaneli.setOpaque(false);
		butonPaneli.add(btnOdunc);
		add(butonPaneli, BorderLayout.EAST);

		// Kartın kendisine tıklanınca detay ve özet penceresi açılır
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				detayAc();
			}
		});
	}

	private void detayAc() {
		new KitapDetayPenceresi(SwingUtilities.getWindowAncestor(this), kitap, userId).setVisible(true);
	}

	// detay penceresinde puan verebilmesi için kartı kimin gördüğünü bilmeli
	public void kullaniciBelirle(int userId) {
		this.userId = userId;
	}

	// Karta "Yorumlar" düğmesi ekler. Çağrılmazsa kartta düğme olmaz.
	public void yorumDugmesiEkle(Consumer<Kitap> islem) {
		JButton btnYorumlar = new JButton("Yorumlar");
		btnYorumlar.addActionListener(e -> islem.accept(kitap));
		butonPaneli.add(btnYorumlar);
		revalidate();
		repaint();
	}

	private JLabel kapakEtiketiOlustur(String dosyaAdi) {
		JLabel lbl = new JLabel("KAPAK", SwingConstants.CENTER);
		lbl.setPreferredSize(new Dimension(90, 130));
		lbl.setOpaque(true);
		lbl.setBackground(Color.LIGHT_GRAY);

		URL yol = KitapKarti.class.getResource("/Kapaklar/" + dosyaAdi);
		if (yol != null) {
			Image kucuk = new ImageIcon(yol).getImage().getScaledInstance(90, 130, Image.SCALE_SMOOTH);
			lbl.setText(null);
			lbl.setIcon(new ImageIcon(kucuk));
		}
		return lbl;
	}

}
