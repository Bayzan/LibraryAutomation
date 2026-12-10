package View;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class IstatistiklerSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	public IstatistiklerSekmesi() {
		setLayout(new BorderLayout());

		// 1) VERİ (şimdilik elle yazıyoruz, sonra veritabanından gelecek)
		DefaultCategoryDataset veri = new DefaultCategoryDataset();
		veri.addValue(7, "Ödünç", "Sefiller");
		veri.addValue(5, "Ödünç", "Nutuk");
		veri.addValue(3, "Ödünç", "Simyacı");

		// 2) GRAFİK
		JFreeChart grafik = ChartFactory.createBarChart("En Çok Ödünç Alınan Kitaplar", // başlık
				"Kitap", // yatay eksen yazısı
				"Kaç kez", // dikey eksen yazısı
				veri);

		// 3) EKRANA KOY
		add(new ChartPanel(grafik), BorderLayout.CENTER);
	}
}
