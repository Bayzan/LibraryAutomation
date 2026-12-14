package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import Model.Istatistik;
import Model.KitapSayisi;

public class IstatistiklerSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	public IstatistiklerSekmesi() {
		setLayout(new BorderLayout(0, 8));
		yenile();
	}

	// her şeyi silip veritabanından baştan kurar
	private void yenile() {
		removeAll();

		// ÜST: sayı kartları
		JPanel kartlar = new JPanel(new GridLayout(1, 0, 8, 0));
		for (Istatistik i : Istatistik.kartlar()) {
			kartlar.add(kart(i));
		}

		JButton btnYenile = new JButton("Yenile");
		btnYenile.addActionListener(e -> yenile());
		JPanel dugme = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		dugme.add(btnYenile);

		JPanel ust = new JPanel(new BorderLayout(0, 4));
		ust.add(dugme, BorderLayout.NORTH);
		ust.add(kartlar, BorderLayout.CENTER);
		add(ust, BorderLayout.NORTH);

		// Orta: üstte iki graik yan yana, altta bir geniş grafik
		JPanel ikili = new JPanel(new GridLayout(1, 2, 8, 0));
		ikili.add(new ChartPanel(cubukGrafik()));
		ikili.add(new ChartPanel(pastaGrafik()));

		JPanel orta = new JPanel(new GridLayout(2, 1, 0, 8));
		orta.add(ikili);
		orta.add(new ChartPanel(aylikGrafik()));
		add(orta, BorderLayout.CENTER);

		revalidate();
		repaint();
	}

	private JPanel kart(Istatistik i) {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.white);
		p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

		JLabel sayi = new JLabel(String.valueOf(i.adet()), SwingConstants.CENTER);
		sayi.setFont(new Font("Dialog", Font.BOLD, 26));
		p.add(sayi, BorderLayout.CENTER);
		p.add(new JLabel(i.etiket(), SwingUtilities.CENTER), BorderLayout.SOUTH);
		return p;
	}

	private JFreeChart cubukGrafik() {
		DefaultCategoryDataset veri = new DefaultCategoryDataset();
		for (Istatistik i : Istatistik.enCokAlinanlar()) {
			veri.addValue(i.adet(), "Ödünç", i.etiket());
		}
		JFreeChart grafik = ChartFactory.createBarChart("En Çok Alınan 5 Kitap", "", "Kaç kez", veri);
		grafik.getCategoryPlot().setOrientation(PlotOrientation.HORIZONTAL);
		grafik.removeLegend();
		tamSayiEkseni(grafik);
		return grafik;
	}

	private JFreeChart pastaGrafik() {
		DefaultPieDataset<String> veri = new DefaultPieDataset<String>();
		for (Istatistik i : Istatistik.kategoriler()) {
			veri.setValue(i.etiket(), i.adet());
		}
		return ChartFactory.createPieChart("Kategorilere Göre Ödünç", veri);
	}

	private JFreeChart aylikGrafik() {
		DefaultCategoryDataset veri = new DefaultCategoryDataset();
		for (Istatistik i : Istatistik.aylikOdunc()) {
			veri.addValue(i.adet(), "Ödünç", i.etiket());
		}
		for (Istatistik i : Istatistik.aylikIade()) {
			veri.addValue(i.adet(), "İade", i.etiket());
		}
		JFreeChart grafik = ChartFactory.createBarChart("Son 6 Ay: Ödünç ve İade", "", "Adet", veri);
		tamSayiEkseni(grafik);
		return grafik;
	}

	private void tamSayiEkseni(JFreeChart grafik) {
		NumberAxis eksen = (NumberAxis) grafik.getCategoryPlot().getRangeAxis();
		eksen.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
	}

}
