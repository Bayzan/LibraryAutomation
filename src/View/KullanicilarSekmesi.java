package View;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.nio.file.attribute.UserDefinedFileAttributeView;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import Helper.Helper;
import Model.User;

public class KullanicilarSekmesi extends JPanel{

	private static final long serialVersionUID = 1L;
	
	private JTable tablo;
	private DefaultTableModel model;
	private JLabel lblToplam;
	private ArrayList<User> kullanicilar = new ArrayList<User>();
	private int yoneticiId;
	
	public KullanicilarSekmesi(int yoneticiId) {
		this.yoneticiId = yoneticiId;
		setLayout(new BorderLayout(0, 8));
		
		String[] sutunlar = {"ID","AD","E-posta", "Tür", "Durum"};
		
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
		add(new JScrollPane(tablo), BorderLayout.CENTER);
		
		lblToplam = new JLabel();
		
		JButton btnDurum = new JButton("Pasife Al / Aktif Et");
		btnDurum.addActionListener(e -> durumDegistir());
				
		JButton btnYenile = new JButton("Yenile");
		btnYenile.addActionListener(e -> kullanicilariYenile());
		
		JPanel alt = new JPanel(new FlowLayout(FlowLayout.LEFT));
		alt.setOpaque(false);
		
		JButton btnYeni = new JButton("Yeni Kullanıcı");
		btnYeni.addActionListener(e -> yeniKullanici());
		
		alt.add(btnYeni);
		alt.add(btnDurum);
		
		alt.add(btnYenile);
		alt.add(lblToplam);
		add(alt, BorderLayout.SOUTH);
		
		kullanicilariYenile();
	}
	
	private void yeniKullanici() {
		Window sahip = SwingUtilities.getWindowAncestor(this);
		KullaniciEklePenceresi pencere = new KullaniciEklePenceresi(sahip);
		pencere.setVisible(true);
		if (pencere.kaydedildiMi()) {
			kullanicilariYenile();
		}
	}
	
	public void kullanicilariYenile() {
		model.setRowCount(0);
		kullanicilar = User.getKullaniciListe();
		for (User u : kullanicilar) {
			model.addRow(new Object[] { u.getId(), u.getName(), u.getMail(), u.getType(), u.isAktif() ? "Aktif" : "Pasif"});
		}
		lblToplam.setText("Toplam " + kullanicilar.size() + " kullanıcı");
	}
	
	private void durumDegistir() {
		int gorunenSatir = tablo.getSelectedRow();
		if (gorunenSatir == -1) {
			Helper.showMsg("Önce tablodan bir kullanıcı seçin.");
			return;
		}
		User u = kullanicilar.get(tablo.convertRowIndexToModel(gorunenSatir));
		
		if (u.getId() == yoneticiId && u.isAktif() ) {
			Helper.showMsg("Kendi hesabınıız pasife alamazsınız");
			return;
		}
		
		String soru = u.isAktif() ? u.getName() + " pasife alınsın mı?" : u.getName() + " tekrar aktif edilsin mi?";
		if (!Helper.confirm(soru)) {
			return;
		}
		
		if (User.aktiflikDegistir(u.getId(), !u.isAktif())) {
			kullanicilariYenile();
		} else {
			Helper.showMsg("error");
		}
	}
	
}
