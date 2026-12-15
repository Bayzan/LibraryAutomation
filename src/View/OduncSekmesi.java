package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import Model.OduncKaydi;

public class OduncSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final Color GECIKMIS_RENK = new Color(255, 170, 170);

	private JTable tablo;
	private DefaultTableModel model;
	private JLabel lblToplam;
	private ArrayList<OduncKaydi> kayitlar = new ArrayList<>();

	public OduncSekmesi() {
		setLayout(new BorderLayout(0, 8));

		String[] sutunlar = { "ID", "Kullanıcı", "Kitap", "Alınma", "Son tarih", "Teslim", "Durum" , "Ceza (TL)"};

		model = new DefaultTableModel(sutunlar, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int satir, int sutun) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int sutun) {
				if (sutun == 0 || sutun == 7) {
					return Integer.class;
				}
				return String.class;
			}
		};

		tablo = new JTable(model) {
			private static final long serialVersionUID = 1L;

			@Override
			public Component prepareRenderer(TableCellRenderer cizici, int satir, int sutun) {
				Component hucre = super.prepareRenderer(cizici, satir, sutun);
				if (!isRowSelected(satir)) {
					OduncKaydi kayit = kayitlar.get(convertRowIndexToModel(satir));
					hucre.setBackground(kayit.gecikmisMi() ? GECIKMIS_RENK : Color.WHITE);
				}
				return hucre;
			}
		};
		tablo.setAutoCreateRowSorter(true);
		tablo.setRowHeight(24);
		add(new JScrollPane(tablo), BorderLayout.CENTER);

		lblToplam = new JLabel();
		JButton btnYenile = new JButton("Yenile");
		btnYenile.addActionListener(e -> oduncleriYenile());

		JPanel alt = new JPanel(new FlowLayout(FlowLayout.LEFT));
		alt.setOpaque(false);
		alt.add(btnYenile);
		alt.add(lblToplam);
		add(alt, BorderLayout.SOUTH);

		oduncleriYenile();
	}

	public void oduncleriYenile() {
		model.setRowCount(0);
		kayitlar = OduncKaydi.listele();
		int gecikmis = 0;
		int toplamCeza = 0;
		for (OduncKaydi k : kayitlar) {
			model.addRow(new Object[] { k.id(), k.kullanici(), k.kitap(), k.alinma().toString(),
					k.sonTarih().toString(), k.teslim() == null ? "-" : k.teslim().toString(), k.durum() , k.ceza()});
			if (k.gecikmisMi()) {
				gecikmis++;
			}
			toplamCeza += k.ceza();
		}
		lblToplam.setText("Toplam " + kayitlar.size() + " kayit, " + gecikmis + " gecikmis, toplam ceza " + toplamCeza + " TL");
	}
}
