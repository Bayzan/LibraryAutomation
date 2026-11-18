package Helper;

import java.sql.Connection;

import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class Helper {

	public static void optionPaneChangeButtonText() {
		UIManager.put("OptionPane.cancelButtonText", "İptal");
		UIManager.put("OptionPane.noButtonText", "Hayır");
		UIManager.put("OptionPane.okButtonText", "Tamam");
		UIManager.put("OptionPane.yesButtonText", "Evet");
	}

	public static void showMsg(String str) {
		optionPaneChangeButtonText();
		String msg = switch (str) {
		case "fill" -> "Tüm alanları doldurunuz";
		case "success" -> "İşlem başarılı";
		case "error" -> "Bir hata gerçekleşti";
		default -> str;
		};

		JOptionPane.showMessageDialog(null, msg, "Mesaj", JOptionPane.INFORMATION_MESSAGE);
	}
	
	
	public static boolean confirm(String str) {
		optionPaneChangeButtonText();
		String msg = switch(str) {
		case "sure" -> "Bu işlemi gerçekleştirmek istiyor musun ?";
		default -> str;
		};
		
		int res = JOptionPane.showConfirmDialog(null, msg,"Dikkat !", JOptionPane.YES_NO_OPTION);
		if (res==0) {
			return true;
		}else {
			return false;
		}
	}

}
