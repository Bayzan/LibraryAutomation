package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Window;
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

import Model.Kitap;

// Bir kitabın kapağını, bilgilerini ve özetini gösteren pencere
public class KitapDetayPenceresi extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);

	public KitapDetayPenceresi(Window sahip, Kitap kitap) {
		super(sahip, kitap.getName(), Dialog.ModalityType.APPLICATION_MODAL);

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
		JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		alt.setOpaque(false);
		alt.add(btnKapat);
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
}
