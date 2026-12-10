package View;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import Helper.Helper;
import Model.YorumKaydi;

public class YorumlarSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTable tablo;
	private DefaultTableModel model;
	private JTextArea txtMetin;
	private JLabel lblToplam;
	private ArrayList<YorumKaydi> yorumlar = new ArrayList<>();

	public YorumlarSekmesi() {
		setLayout(new BorderLayout(0, 8));

		String[] sutunlar = { "ID", "Kullanıcı", "Kitap", "Yorum", "Tarih" };

		model = new DefaultTableModel(sutunlar, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int satir, int sutun) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int sutun) {
				if (sutun == 0) {
					return Integer.class;
				}
				return String.class;
			}
		};

		tablo = new JTable(model);
		tablo.setAutoCreateRowSorter(true);
		tablo.setRowHeight(24);
		tablo.getSelectionModel().addListSelectionListener(e -> secileniGoster());
		add(new JScrollPane(tablo), BorderLayout.CENTER);

		txtMetin = new JTextArea(4, 20);
		txtMetin.setEditable(false);
		txtMetin.setLineWrap(true);
		txtMetin.setWrapStyleWord(true);

		JButton btnSil = new JButton("Yorumu Sil");
		btnSil.addActionListener(e -> yorumSil());

		JButton btnYenile = new JButton("Yenile");
		btnYenile.addActionListener(e -> yorumlariYenile());

		lblToplam = new JLabel();

		JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		butonlar.setOpaque(false);
		butonlar.add(btnYenile);
		butonlar.add(btnSil);
		butonlar.add(lblToplam);

		JPanel alt = new JPanel(new BorderLayout());
		alt.setOpaque(false);
		alt.add(new JScrollPane(txtMetin), BorderLayout.CENTER);
		alt.add(butonlar, BorderLayout.SOUTH);
		add(alt, BorderLayout.SOUTH);

		yorumlariYenile();
	}

	public void yorumlariYenile() {
		model.setRowCount(0);
		yorumlar = YorumKaydi.listele();
		DateTimeFormatter bicim = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
		for (YorumKaydi y : yorumlar) {
			model.addRow(new Object[] { y.id(), y.kullanici(), y.kitap(), y.metin(), y.tarih().format(bicim) });
		}
		lblToplam.setText("Toplam " + yorumlar.size() + " yorum");
	}

	private void secileniGoster() {
		int gorunenSatir = tablo.getSelectedRow();
		if (gorunenSatir == -1) {
			txtMetin.setText("");
			return;
		}
		YorumKaydi y = yorumlar.get(tablo.convertRowIndexToModel(gorunenSatir));
		txtMetin.setText(y.metin());
	}

	private void yorumSil() {
		int gorunenSatir = tablo.getSelectedRow();
		if (gorunenSatir == -1) {
			Helper.showMsg("Önce tablodan bir yorum seçin.");
			return;
		}
		YorumKaydi y = yorumlar.get(tablo.convertRowIndexToModel(gorunenSatir));

		if (!Helper.confirm(y.kullanici() + " adlı kullanıcının yorumu silinsin mi?")) {
			return;
		}

		if (YorumKaydi.sil(y.id())) {
			yorumlariYenile();
		} else {
			Helper.showMsg("error");
		}
	}
}
