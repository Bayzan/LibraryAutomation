package View;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

import Helper.Asistan;

public class AsistanSekmesi extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTextField txtSoru;
	private JButton btnSor;
	private JTextArea txtCevap;

	public AsistanSekmesi() {
		setLayout(new BorderLayout(0, 8));

		// üst: soru kutusu ve düğme
		txtSoru = new JTextField();
		btnSor = new JButton("Sor");
		btnSor.addActionListener(e -> sor());
		txtSoru.addActionListener(e -> btnSor.doClick()); // Enter'a basınca da sorsun

		JPanel ust = new JPanel(new BorderLayout(8, 0));
		ust.setOpaque(false);
		ust.add(txtSoru, BorderLayout.CENTER);
		ust.add(btnSor, BorderLayout.EAST);
		add(ust, BorderLayout.NORTH);

		// orta: cevap alanı
		txtCevap = new JTextArea("Kütüphaneyle ilgili bir soru yazın.\nÖrnek: Bu ay kaç kitap ödünç alındı?");
		txtCevap.setEditable(false);
		txtCevap.setLineWrap(true);
		txtCevap.setWrapStyleWord(true);
		txtCevap.setFont(new Font("Dialog", Font.PLAIN, 15));
		add(new JScrollPane(txtCevap), BorderLayout.CENTER);
	}

	private void sor() {
		String soru = txtSoru.getText().trim();
		if (soru.isEmpty()) {
			return;
		}

		btnSor.setEnabled(false);
		txtCevap.setText("Düşünüyor...");

		// model birkaç saniye sürüyor: pencere donmasın diye arka planda çalıştırıyoruz
		new SwingWorker<String, Void>() {

			@Override
			protected String doInBackground() throws Exception {
				String sql = Asistan.sqlUret(soru);
				if (sql == null) {
					return "Cevap alınamadı, tekrar deneyin.";
				}
				return Asistan.calistir(sql) + "\n\nÇalıştırılan sorgu:\n" + sql;
			}

			@Override
			protected void done() {
				try {
					txtCevap.setText(get());
				} catch (Exception e) {
					e.printStackTrace();
					txtCevap.setText("Asistana ulaşılamadı. Ollama çalışıyor mu?");
				}
				btnSor.setEnabled(true);
			}
		}.execute();
	}
}
