package Helper;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SifreHash {

	private static final int TUR = 600000;

	public static String hashle(String sifre) {
		byte[] tuz = new byte[16];
		new SecureRandom().nextBytes(tuz);
		byte[] hash = karistir(sifre, tuz, TUR);
		Base64.Encoder kodla = Base64.getEncoder();
		return TUR + ":" + kodla.encodeToString(tuz) + ":" + kodla.encodeToString(hash);
	}

	public static boolean dogrula(String sifre, String kayit) {
		if (kayit == null) {
			return false;
		}
		String[] parca = kayit.split(":");
		if (parca.length != 3) {
			return false;
		}
		try {
			int tur = Integer.parseInt(parca[0]);
			byte[] tuz = Base64.getDecoder().decode(parca[1]);
			byte[] beklenen = Base64.getDecoder().decode(parca[2]);
			return MessageDigest.isEqual(beklenen, karistir(sifre, tuz, tur));
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	private static byte[] karistir(String sifre, byte[] tuz, int tur) {
		try {
			PBEKeySpec tarif = new PBEKeySpec(sifre.toCharArray(), tuz, tur, 256);
			SecretKeyFactory fabrika = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			return fabrika.generateSecret(tarif).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Şifre hash'lenemedi", e);
		}
	}

	// Sadece denemek için
	public static void main(String[] args) {
		String bir = hashle("1234");
		String iki = hashle("1234");
		System.out.println("1. hash : " + bir);
		System.out.println("2. hash : " + iki);
		System.out.println("ayni mi : " + bir.equals(iki));
		System.out.println("uzunluk : " + bir.length());
		System.out.println("dogru sifre (1. kayit): " + dogrula("1234", bir));
		System.out.println("dogru sifre (2. kayit): " + dogrula("1234", iki));
		System.out.println("yanlis sifre          : " + dogrula("1235", bir));
		System.out.println("duz yazi kayit        : " + dogrula("1234", "1234"));
		long t = System.currentTimeMillis();
		dogrula("1234", bir);
		System.out.println("bir dogrulama suresi  : " + (System.currentTimeMillis() - t) + " ms");
	}

}
