package View;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import Helper.DBConnection;
import Helper.Helper;
import Model.Vatandas;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Font;
import javax.swing.JTabbedPane;
import java.awt.SystemColor;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.BoxLayout;
import Model.Kitap;
import Model.Loan;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.awt.event.ActionEvent;
import javax.swing.JComboBox;

public class VatandasAnaSayfaGUI extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel w_pane;
	private Vatandas vatandas;
	private JTextField fld_kitapName;
	private JPanel kartAlani;
	private JPanel oduncAlani;
	private ArrayList<String> KitapKategorileri;
	private ArrayList<String> KitapDilleri;
	private JComboBox<String> comboBox_kategori;
	private JComboBox<String> comboBox_dil;
	private ArrayList<Kitap> oduncKitaplar;
	private JLabel lbl_kitapSayisi;
	private OduncGecmisiSekmesi gecmisSekmesi;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					VatandasAnaSayfaGUI frame = new VatandasAnaSayfaGUI(new Vatandas());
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
	public VatandasAnaSayfaGUI(Vatandas vatandas) {
		this.vatandas = vatandas;
		setResizable(false);
		setBackground(SystemColor.window);
		setTitle("Kütüphane Yönetim Sistemi");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1143, 691);
		setLocationRelativeTo(null);
		w_pane = new JPanel();
		w_pane.setBackground(new Color(255, 239, 213));
		w_pane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(w_pane);
		w_pane.setLayout(null);

		JLabel lblNewLabel = new JLabel("Hoş geldiniz sayın " + vatandas.getName());
		lblNewLabel.setFont(new Font("Dialog", Font.BOLD, 16));
		lblNewLabel.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel.setBounds(12, 31, 293, 31);
		w_pane.add(lblNewLabel);

		JTabbedPane w_tabpane = new JTabbedPane(JTabbedPane.TOP);
		w_tabpane.setBounds(12, 107, 1091, 545);
		w_pane.add(w_tabpane);

		JPanel panel_kitapAl = new JPanel();
		panel_kitapAl.setBorder(new CompoundBorder());
		panel_kitapAl.setBackground(new Color(128, 128, 128));
		w_tabpane.addTab("Kitap İşlemleri", null, panel_kitapAl, null);
		panel_kitapAl.setLayout(null);

		JScrollPane w_scrollKitaplar = new JScrollPane();
		w_scrollKitaplar.setBounds(189, 12, 885, 492);
		panel_kitapAl.add(w_scrollKitaplar);

		kartAlani = new JPanel();
		kartAlani.setLayout(new BoxLayout(kartAlani, BoxLayout.Y_AXIS));
		w_scrollKitaplar.setViewportView(kartAlani);
		w_scrollKitaplar.getVerticalScrollBar().setUnitIncrement(20);

		JLabel lblNewLabel_2 = new JLabel("Kategori");
		lblNewLabel_2.setForeground(Color.WHITE);
		lblNewLabel_2.setFont(new Font("Dialog", Font.BOLD, 17));
		lblNewLabel_2.setBounds(12, 66, 108, 24);
		panel_kitapAl.add(lblNewLabel_2);

		KitapKategorileri = Kitap.KitapKategorileriListesi();
		comboBox_kategori = new JComboBox();
		comboBox_kategori.addItem("Tümü");
		for (String s : KitapKategorileri) {
			comboBox_kategori.addItem(s);
		}
		comboBox_kategori.setBounds(12, 100, 165, 26);
		panel_kitapAl.add(comboBox_kategori);

		JLabel lblNewLabel_2_1 = new JLabel("Dil");
		lblNewLabel_2_1.setForeground(Color.WHITE);
		lblNewLabel_2_1.setFont(new Font("Dialog", Font.BOLD, 17));
		lblNewLabel_2_1.setBounds(12, 177, 108, 24);
		panel_kitapAl.add(lblNewLabel_2_1);

		KitapDilleri = Kitap.KitapDilListesi();
		comboBox_dil = new JComboBox();
		comboBox_dil.addItem("Tümü");
		for (String s : KitapDilleri) {
			comboBox_dil.addItem(s);
		}
		comboBox_dil.setBounds(12, 213, 165, 26);
		panel_kitapAl.add(comboBox_dil);

		JButton btnNewButton = new JButton("Uygula");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArananKitaplariListele();
			}
		});
		btnNewButton.setFont(new Font("Dialog", Font.BOLD, 15));
		btnNewButton.setBounds(34, 279, 105, 27);
		panel_kitapAl.add(btnNewButton);

		JPanel panel_teslimEt = new JPanel();
		panel_teslimEt.setBorder(new CompoundBorder());
		panel_teslimEt.setBackground(new Color(128, 128, 128));
		w_tabpane.addTab("Kitaplarım", null, panel_teslimEt, null);
		panel_teslimEt.setLayout(null);

		lbl_kitapSayisi = new JLabel("Mevcut kitap sayınız : " + Loan.aktifOduncSayisi(vatandas.getId()));
		lbl_kitapSayisi.setFont(new Font("Dialog", Font.BOLD, 16));
		lbl_kitapSayisi.setBounds(24, 23, 254, 33);
		panel_teslimEt.add(lbl_kitapSayisi);

		JScrollPane scrollPane_oduncKitaplar = new JScrollPane();
		scrollPane_oduncKitaplar.setBounds(0, 68, 1086, 436);
		panel_teslimEt.add(scrollPane_oduncKitaplar);

		oduncAlani = new JPanel();
		oduncAlani.setLayout(new BoxLayout(oduncAlani, BoxLayout.Y_AXIS));
		scrollPane_oduncKitaplar.setViewportView(oduncAlani);
		scrollPane_oduncKitaplar.getVerticalScrollBar().setUnitIncrement(20);
		
		gecmisSekmesi = new OduncGecmisiSekmesi(vatandas.getId());
        w_tabpane.addTab("Ödünç Geçmişim", null, gecmisSekmesi, null);

		KitaplarıListele();
		OduncKitaplarıListele();
		// kartAlani.add(new KitapKarti(Kitap.getKitapList().get(0)));

		JLabel lblNewLabel_1 = new JLabel("Kitap adı veya yazar yazın");
		lblNewLabel_1.setBounds(294, 30, 320, 34);
		w_pane.add(lblNewLabel_1);
		lblNewLabel_1.setForeground(Color.BLACK);
		lblNewLabel_1.setFont(new Font("Cantarell", Font.ITALIC, 16));

		fld_kitapName = new JTextField();
		fld_kitapName.setForeground(Color.BLACK);
		fld_kitapName.setBackground(Color.WHITE);
		fld_kitapName.setBounds(294, 61, 584, 34);
		w_pane.add(fld_kitapName);
		fld_kitapName.setFont(new Font("Dialog", Font.PLAIN, 16));
		fld_kitapName.setColumns(10);
		fld_kitapName.addActionListener(e -> ArananKitaplariListele()); // Enter'a basınca da arar

		JButton btn_kitapAra = new JButton("Ara");
		btn_kitapAra.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArananKitaplariListele();
			}
		});
		btn_kitapAra.setBounds(890, 61, 87, 34);
		w_pane.add(btn_kitapAra);
		btn_kitapAra.setFont(new Font("Dialog", Font.BOLD, 15));

	}

	public void KitaplarıListele() {
		for (Kitap k : Kitap.getKitapList()) {
			KitapKarti kart = new KitapKarti(k, this::oduncAl);
			kart.yorumDugmesiEkle(this::yorumlariAc);
			kart.kullaniciBelirle(vatandas.getId());
			kartAlani.add(kart);
		}
	}

	public void OduncKitaplarıListele() {
		oduncKitaplar = Loan.OduncKitaplariListele(vatandas.getId());
		for (Kitap k : oduncKitaplar) {
			KitapKarti kart = new KitapKarti(k, this::teslimEt, "Geri Ver", true);
			kart.yorumDugmesiEkle(this::yorumlariAc);
			kart.kullaniciBelirle(vatandas.getId());
			oduncAlani.add(kart);
		}
	}

	public void oduncKitaplariniYenile() {
		oduncAlani.removeAll();
		OduncKitaplarıListele();
		oduncAlani.revalidate();
		oduncAlani.repaint();
	}

	public void teslimEt(Kitap kitap) {
		boolean control = Loan.KitapTeslimEt(kitap, vatandas.getId());
		if (control == false) {
			Helper.showMsg("error");
			return;
		}
		Helper.showMsg("success");
		oduncKitaplariniYenile();
		KitaplariYenile();
		labelYenile();
		gecmisSekmesi.yenile();
	}

	public void labelYenile() {
		lbl_kitapSayisi.setText("Mevcut kitap sayınız : " + Loan.aktifOduncSayisi(vatandas.getId()));
	}

	public void ArananKitaplariListele() {
		String kategori = null;
		if (comboBox_kategori.getSelectedIndex() != 0) {
			kategori = (String) comboBox_kategori.getSelectedItem();
		}
		String dil = null;
		if (comboBox_dil.getSelectedIndex() != 0) {
			dil = comboBox_dil.getSelectedItem().toString();
		}

		kartAlani.removeAll();
		for (Kitap k : Kitap.filtreliKitapList(fld_kitapName.getText(), kategori, dil)) {
			KitapKarti kart = new KitapKarti(k, this::oduncAl);
			kart.yorumDugmesiEkle(this::yorumlariAc);
			kart.kullaniciBelirle(vatandas.getId());
			kartAlani.add(kart);
		}
		kartAlani.revalidate();
		kartAlani.repaint();
	}

	public void yorumlariAc(Kitap kitap) {
		YorumPenceresi pencere = new YorumPenceresi(this, kitap, vatandas.getId());
		pencere.setVisible(true);
	}

	public void KitaplariYenile() {
		kartAlani.removeAll();
		KitaplarıListele();
		kartAlani.revalidate();
		kartAlani.repaint();
	}

	public void oduncAl(Kitap kitap) {
		int aktifSayi = Loan.aktifOduncSayisi(vatandas.getId());
		if (aktifSayi == -1) {
			Helper.showMsg("error");
			return;
		}
		if (Loan.zatenAldiMi(vatandas.getId(), kitap.getId())) {
			Helper.showMsg("Bu kitabı zaten ödünç aldınız !");
			return;
		}
		if (aktifSayi >= 2) {
			Helper.showMsg("Aynı anda en fazla 2 kitap alabilirsiniz !");
			return;
		}
		if (Loan.oduncAl(vatandas.getId(), kitap.getId())) {
			Helper.showMsg("success");
			KitaplariYenile();
			oduncKitaplariniYenile();
			labelYenile();
			 gecmisSekmesi.yenile();

		} else {
			Helper.showMsg("Kitap ödünç alınamadı");
		}
	}
}
