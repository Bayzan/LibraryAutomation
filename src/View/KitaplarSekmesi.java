package View;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import Helper.Helper;
import Model.Kitap;

public class KitaplarSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTable tablo;
	private DefaultTableModel model;
	private JLabel lblToplam;
	private ArrayList<Kitap> kitaplar = new ArrayList<>();

	public KitaplarSekmesi() {
		setLayout(new BorderLayout(0, 8));

		String[] sutunlar = { "ID", "Ad", "Yazar", "Yayınevi", "Yıl", "Sayfa", "Kategori", "Dil", "Stok" };

		model = new DefaultTableModel(sutunlar, 0) {
			private static final long serialVersionUID = 1L;

			// Hücreler tabloda yazılarak değiştirilmesin
			@Override
			public boolean isCellEditable(int satir, int sutun) {
				return false;
			}

			// Sayı sutunları sayı gibi sıralansın
			@Override
			public Class<?> getColumnClass(int sutun) {
				if (sutun == 0 || sutun == 4 || sutun == 5 || sutun == 8) {
					return Integer.class;
				}
				return String.class;
			}
		};

		tablo = new JTable(model);
		tablo.setAutoCreateRowSorter(true);
		tablo.setRowHeight(24);

		int[] genislikler = { 40, 220, 160, 120, 60, 60, 110, 90, 50 };
		for (int i = 0; i < genislikler.length; i++) {
			tablo.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);
		}

		add(new JScrollPane(tablo), BorderLayout.CENTER);

		// ALT: toplam yazısı ve Yenile düğmesi
		lblToplam = new JLabel();
		
		JButton btnDuzenle = new JButton("Düzenle");
		btnDuzenle.addActionListener(e -> duzenle());
		
		JButton btnYenile = new JButton("Yenile");
		btnYenile.addActionListener(e -> kitaplariYenile());

		JPanel alt = new JPanel(new FlowLayout(FlowLayout.LEFT));
		alt.setOpaque(false);
		JButton btnYeni = new JButton("Yeni Kitap");
		btnYeni.addActionListener(e -> yeniKitap());
		
		alt.add(btnYeni);
		alt.add(btnYenile);
		alt.add(btnDuzenle);
		alt.add(lblToplam);
		add(alt, BorderLayout.SOUTH);

		kitaplariYenile();
	}

	// Veritabanındakikitapları tekrar okuyup tabloyu baştan doldurur
	public void kitaplariYenile() {
		model.setRowCount(0);
		kitaplar = Kitap.getKitapList();
		for (Kitap k : kitaplar) {
			model.addRow(new Object[] { k.getId(), k.getName(), k.getAuthorName(), k.getPubliser(), k.getPublishDate(),
					k.getPageNumber(), k.getCategory(), k.getLanguage(), k.getCount() });
		}
		lblToplam.setText("Toplam " + kitaplar.size() + " kitap");
	}
	
	private Kitap seciliKitap() {
		int gorunenSatir = tablo.getSelectedRow();
		if (gorunenSatir == -1) {
			return null;
		}
		int modelSatiri = tablo.convertRowIndexToModel(gorunenSatir);
		return kitaplar.get(modelSatiri);
	}
	
	private void yeniKitap() {
		Window sahip = SwingUtilities.getWindowAncestor(this);
		KitapDuzenlePenceresi pencere = new KitapDuzenlePenceresi(sahip, new Kitap());
		pencere.setVisible(true);
		if (pencere.kaydedildiMi()) {
			kitaplariYenile();
		}
	}
	
	private void duzenle() {
		Kitap kitap = seciliKitap();
		if (kitap == null) {
			Helper.showMsg("Önce tablodan bir kitap seçin.");
			return;
		}
		Window sahip = SwingUtilities.getWindowAncestor(this);
		KitapDuzenlePenceresi pencere = new KitapDuzenlePenceresi(sahip, kitap);
		pencere.setVisible(true);
		if (pencere.kaydedildiMi()) {
			kitaplariYenile();
		}
	}
}
