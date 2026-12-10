package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.ArrayList;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import Helper.Helper;
import Model.Comment;
import Model.Kitap;

public class YorumPenceresi extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final int SINIR = 3000;
	private static final int KART_GENISLIK = 490;
	private static final Color ARKA_PLAN = new Color(255, 239, 213);

	private Kitap kitap;
	private int userId;
	private JPanel listePaneli;
	private JScrollPane listeKaydirma;
	private JTextArea txtYorum;
	private JLabel lblSayac;
	private JButton btnGonder;

	public YorumPenceresi(Window sahip, Kitap kitap, int userId) {
		super(sahip, "Yorumlar", Dialog.ModalityType.APPLICATION_MODAL);
		this.kitap = kitap;
		this.userId = userId;

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(560, 660);
		setResizable(false);
		setLocationRelativeTo(sahip);

		JPanel icerik = new JPanel(new BorderLayout(0, 10));
		icerik.setBackground(ARKA_PLAN);
		icerik.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		setContentPane(icerik);

		// ÜST: kitabın adı ve yazarı
		JPanel ust = new JPanel(new GridLayout(0, 1));
		ust.setOpaque(false);
		JLabel lblAd = new JLabel(kitap.getName());
		lblAd.setFont(new Font("Dialog", Font.BOLD, 18));
		ust.add(lblAd);
		ust.add(new JLabel(kitap.getAuthorName()));
		icerik.add(ust, BorderLayout.NORTH);

		// ORTA: yorum listesi (kaydırılabilir)
		listePaneli = new JPanel();
		listePaneli.setLayout(new BoxLayout(listePaneli, BoxLayout.Y_AXIS));
		listePaneli.setBackground(ARKA_PLAN);
		listeKaydirma = new JScrollPane(listePaneli);
		listeKaydirma.getVerticalScrollBar().setUnitIncrement(16);
		icerik.add(listeKaydirma, BorderLayout.CENTER);

		// ALT: yorum yazma alanı (ya da "yazamazsın" uyarısı)
		icerik.add(altPaneliOlustur(), BorderLayout.SOUTH);

		yorumlariYenile();
	}

	private JPanel altPaneliOlustur() {
		JPanel alt = new JPanel(new BorderLayout(0, 6));
		alt.setOpaque(false);

		JButton btnKapat = new JButton("Kapat");
		btnKapat.addActionListener(e -> dispose());

		JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		butonlar.setOpaque(false);

		if (!Comment.yorumYazabilirMi(userId, kitap.getId())) {
			alt.add(new JLabel("Yorum yazmak için bu kitabı ödünç almış olmanız gerekir."), BorderLayout.CENTER);
			butonlar.add(btnKapat);
			alt.add(butonlar, BorderLayout.SOUTH);
			return alt;
		}

		String eskiYorum = Comment.kullanicininYorumu(userId, kitap.getId());

		txtYorum = new JTextArea(4, 40);
		txtYorum.setLineWrap(true);
		txtYorum.setWrapStyleWord(true);
		if (eskiYorum != null) {
			txtYorum.setText(eskiYorum);
		}

		lblSayac = new JLabel();
		sayacGuncelle();
		txtYorum.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				sayacGuncelle();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				sayacGuncelle();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				sayacGuncelle();
			}
		});

		btnGonder = new JButton(eskiYorum == null ? "Gönder" : "Yorumu Güncelle");
		btnGonder.addActionListener(e -> gonder());

		butonlar.add(btnGonder);
		butonlar.add(btnKapat);

		JPanel satir = new JPanel(new BorderLayout());
		satir.setOpaque(false);
		satir.add(lblSayac, BorderLayout.WEST);
		satir.add(butonlar, BorderLayout.EAST);

		alt.add(new JLabel("Yorumunuz:"), BorderLayout.NORTH);
		alt.add(new JScrollPane(txtYorum), BorderLayout.CENTER);
		alt.add(satir, BorderLayout.SOUTH);
		return alt;
	}

	private void sayacGuncelle() {
		int n = txtYorum.getText().length();
		lblSayac.setText(n + " / " + SINIR);
		lblSayac.setForeground(n > SINIR ? Color.RED : Color.DARK_GRAY);
	}

	private void gonder() {
		Helper.optionPaneChangeButtonText();
		String metin = txtYorum.getText().trim();
		if (metin.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Yorum boş olamaz.", "Mesaj", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		if (metin.length() > SINIR) {
			JOptionPane.showMessageDialog(this, "Yorum en fazla " + SINIR + " karakter olabilir.", "Mesaj",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		if (Comment.yorumKaydet(userId, kitap.getId(), metin)) {
			btnGonder.setText("Yorumu Güncelle");
			yorumlariYenile();
			JOptionPane.showMessageDialog(this, "Yorumunuz kaydedildi.", "Mesaj", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Yorum kaydedilemedi.", "Mesaj", JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void yorumlariYenile() {
		listePaneli.removeAll();
		ArrayList<Comment> yorumlar = Comment.yorumlariGetir(kitap.getId());
		if (yorumlar.isEmpty()) {
			JLabel bos = new JLabel("Bu kitap için henüz yorum yazılmamış.");
			bos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
			listePaneli.add(bos);
		} else {
			for (Comment c : yorumlar) {
				listePaneli.add(yorumKartiOlustur(c));
				listePaneli.add(Box.createVerticalStrut(8));
			}
		}
		listePaneli.revalidate();
		listePaneli.repaint();
		SwingUtilities.invokeLater(() -> listeKaydirma.getVerticalScrollBar().setValue(0));
	}

	private JPanel yorumKartiOlustur(Comment c) {
		JPanel kart = new JPanel(new BorderLayout(0, 4));
		kart.setBackground(Color.WHITE);
		kart.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				BorderFactory.createEmptyBorder(8, 8, 8, 8)));

		JLabel baslik = new JLabel(c.getYazar() + "  •  " + c.getTarih());
		baslik.setFont(new Font("Dialog", Font.BOLD, 13));
		kart.add(baslik, BorderLayout.NORTH);

		// Yorum metni JLabel'e değil JTextArea'ya yazılır: JLabel "<html>..." gibi
		// yazıları kod olarak çizerdi.
		JTextArea metin = new JTextArea(c.getMetin());
		metin.setEditable(false);
		metin.setLineWrap(true);
		metin.setWrapStyleWord(true);
		metin.setOpaque(false);
		metin.setFont(new Font("Dialog", Font.PLAIN, 13));
		// Satır kaç tane olacağı genişliğe bağlı. Önce genişliği veriyoruz,
		// sonra yüksekliğini hesaplatıyoruz.
		metin.setSize(new Dimension(KART_GENISLIK - 20, 1));
		kart.add(metin, BorderLayout.CENTER);

		kart.setAlignmentX(LEFT_ALIGNMENT);
		kart.setPreferredSize(new Dimension(KART_GENISLIK, kart.getPreferredSize().height));
		kart.setMaximumSize(new Dimension(KART_GENISLIK, kart.getPreferredSize().height));
		return kart;
	}

}