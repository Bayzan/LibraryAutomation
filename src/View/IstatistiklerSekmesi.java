package View;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.data.category.DefaultCategoryDataset;

import Model.KitapSayisi;

public class IstatistiklerSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	public IstatistiklerSekmesi() {
		setLayout(new BorderLayout());

		// 1) VERİ
		DefaultCategoryDataset veri = new DefaultCategoryDataset();
		for (KitapSayisi k : KitapSayisi.enCokOdunc()) {
			veri.addValue(k.adet(), "Ödünç", k.kitap());
		}

		// 2) GRAFİK
		JFreeChart grafik = ChartFactory.createBarChart("En Çok Ödünç Alınan Kitaplar", // başlık
				"Kitap", // yatay eksen yazısı
				"Kaç kez", // dikey eksen yazısı
				veri);

		// dikey eksende sadece tam sayılar görünsün
		NumberAxis dikeyEksen = (NumberAxis) grafik.getCategoryPlot().getRangeAxis();
		dikeyEksen.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

		// 3) EKRANA KOY
		add(new ChartPanel(grafik), BorderLayout.CENTER);
	}
}
