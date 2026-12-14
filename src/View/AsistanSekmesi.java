package View;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import Helper.Asistan;
import Model.Istatistik;

public class AsistanSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	// arka planın ekrana teslim ettiği paket: yazı ve (varsa) grafik
	private record Cevap(String yazi, JFreeChart grafik) {
	}

	private JTextField txtSoru;
	private JButton btnSor;
	private JTextArea txtCevap;
	private JPanel orta;

	public AsistanSekmesi() {
		setLayout(new BorderLayout(0, 8));

		txtSoru = new JTextField();
		btnSor = new JButton("Sor");
		btnSor.addActionListener(e -> sor());
		txtSoru.addActionListener(e -> btnSor.doClick());

		JPanel ust = new JPanel(new BorderLayout(8, 0));
		ust.setOpaque(false);
		ust.add(txtSoru, BorderLayout.CENTER);
		ust.add(btnSor, BorderLayout.EAST);
		add(ust, BorderLayout.NORTH);

		txtCevap = new JTextArea("Kütüphaneyle ilgili bir soru yazın.\n"
				+ "Örnek: Son 3 ayda ödünç alınan kitapların kategorilere göre pasta grafiği");
		txtCevap.setEditable(false);
		txtCevap.setLineWrap(true);
		txtCevap.setWrapStyleWord(true);
		txtCevap.setFont(new Font("Dialog", Font.PLAIN, 15));

		orta = new JPanel(new BorderLayout(0, 8));
		add(orta, BorderLayout.CENTER);
		goster(null);
	}

	// ortadaki alanı yeniden kurar: grafik varsa üstte grafik, altta yazı
	private void goster(JFreeChart grafik) {
		orta.removeAll();
		JScrollPane kaydirma = new JScrollPane(txtCevap);
		if (grafik == null) {
			orta.add(kaydirma, BorderLayout.CENTER);
		} else {
			kaydirma.setPreferredSize(new Dimension(100, 110));
			orta.add(new ChartPanel(grafik), BorderLayout.CENTER);
			orta.add(kaydirma, BorderLayout.SOUTH);
		}
		orta.revalidate();
		orta.repaint();
	}

	private void sor() {
		String soru = txtSoru.getText().trim();
		if (soru.isEmpty()) {
			return;
		}

		btnSor.setEnabled(false);
		txtCevap.setText("Düşünüyor...");
		goster(null);

		new SwingWorker<Cevap, Void>() {

			@Override
			protected Cevap doInBackground() throws Exception {
				String sql = Asistan.sqlUret(soru);
				if (sql == null) {
					return new Cevap("Cevap alınamadı, tekrar deneyin.", null);
				}
				String yazi = Asistan.calistir(sql) + "\n\nÇalıştırılan sorgu:\n" + sql;

				// grafik isteyip istemediğine model değil biz karar veriyoruz
				String kucuk = soru.toLowerCase(Locale.forLanguageTag("tr"));
				boolean pasta = kucuk.contains("pasta");
				JFreeChart grafik = null;
				if (pasta || kucuk.contains("grafik") || kucuk.contains("çubuk")) {
					try {
						grafik = grafikCiz(soru, Asistan.grafikVerisi(sql), pasta);
					} catch (Exception e) {
						e.printStackTrace();
					}
					if (grafik == null) {
						yazi = "(Bu sonuçtan grafik çizilemedi.)\n" + yazi;
					}
				}
				return new Cevap(yazi, grafik);
			}

			@Override
			protected void done() {
				try {
					Cevap cevap = get();
					txtCevap.setText(cevap.yazi());
					txtCevap.setCaretPosition(0);
					goster(cevap.grafik());
				} catch (Exception e) {
					e.printStackTrace();
					txtCevap.setText("Asistana ulaşılamadı. Ollama çalışıyor mu?");
				}
				btnSor.setEnabled(true);
			}
		}.execute();
	}

	// veri yoksa null döner
	private JFreeChart grafikCiz(String baslik, ArrayList<Istatistik> liste, boolean pasta) {
		if (liste.isEmpty()) {
			return null;
		}
		if (pasta) {
			DefaultPieDataset<String> veri = new DefaultPieDataset<String>();
			for (Istatistik i : liste) {
				veri.setValue(i.etiket(), i.adet());
			}
			return ChartFactory.createPieChart(baslik, veri);
		}
		DefaultCategoryDataset veri = new DefaultCategoryDataset();
		for (Istatistik i : liste) {
			veri.addValue(i.adet(), "Adet", i.etiket());
		}
		return ChartFactory.createBarChart(baslik, "", "Adet", veri);
	}
}
