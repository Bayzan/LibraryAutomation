package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import Model.OduncKaydi;

public class OduncGecmisiSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final Color GECIKMIS_RENK = new Color(255, 170, 170);

	private int userId;
	private JTable tablo;
	private DefaultTableModel model;
	private JLabel lblOzet;
	private ArrayList<OduncKaydi> kayitlar = new ArrayList<>();

	public OduncGecmisiSekmesi(int userId) {
		this.userId = userId;
		setLayout(new BorderLayout(0, 8));

		String[] sutunlar = { "Kitap", "Alınma", "Son tarih", "Teslim", "Durum", "Ceza (TL)" };

		model = new DefaultTableModel(sutunlar, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int satir, int sutun) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int sutun) {
				if (sutun == 5) {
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
					hucre.setBackground(kayit.gecikmisMi() ? GECIKMIS_RENK : Color.white);
				}
				return hucre;
			}
		};
		tablo.setAutoCreateRowSorter(true);
		tablo.setRowHeight(24);
		add(new JScrollPane(tablo), BorderLayout.CENTER);

		lblOzet = new JLabel();
		add(lblOzet, BorderLayout.SOUTH);

		yenile();
	}

	public void yenile() {
		model.setRowCount(0);
		kayitlar = OduncKaydi.kullaniciyaGore(userId);
		int toplamCeza = 0;
		for (OduncKaydi k : kayitlar) {
			model.addRow((new Object[] { k.kitap(), k.alinma().toString(), k.sonTarih().toString(),
					k.teslim() == null ? "-" : k.teslim().toString(), k.durum(), k.ceza() }));
			toplamCeza += k.ceza();
		}
		lblOzet.setText("Toplam " + kayitlar.size() + " ödünç, toplam ceza " + toplamCeza + " TL");
	}
}
