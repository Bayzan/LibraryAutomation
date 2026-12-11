package Helper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class OllamaDeneme {

	public static void main(String[] args) throws IOException, InterruptedException {

		// 1) modele göndereceğizmiz istek (JSON)
		String istekMetni = """
				{
					"model": "qwen3:4b",
					"prompt": "Java nedir ? Tek cümleyle anlat.",
					"think" : false,
					"stream": false,
					"format": {
						"type": "object",
						"properties": { "cevap": { "type": "string" } },
						"required": ["cevap"]
					},
					"options": { "temperature": 0 , "num_predict": 200 }
				}
				""";

		// 2)isteği hazırla: nereye, ne gönderilecek
		HttpRequest istek = HttpRequest.newBuilder().uri(URI.create("http://localhost:11434/api/generate"))
				.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(istekMetni))
				.build();

		// 3) gönder ve cevabı bekle
		HttpClient istemci = HttpClient.newHttpClient();
		System.out.println("Soru gönderildi, bekleniyor...");
		HttpResponse<String> cevap = istemci.send(istek, HttpResponse.BodyHandlers.ofString());

		// 4) gelen yığının içinden sadece cavabı ayıkla
		System.out.println("Durum kodu: " + cevap.statusCode());

		// dış paket: Ollama'nın gönderdiği JSON
		JsonObject disPaket = JsonParser.parseString(cevap.body()).getAsJsonObject();
		String response = disPaket.get("response").getAsString();

		// model sınıra takılıp yarıda kaldıysa JSON da yarımdır, okumayı çalışma
		if (disPaket.get("done_reason").getAsString().equals("length")) {
			System.out.println("Model sözü çok uzattı, cevap yarım kaldı. Tekrar dene.");
			return;
		}

		// iç paket: mnodelin yazdığı JSON {"cevap": "..."}
		JsonObject icPaket = JsonParser.parseString(response).getAsJsonObject();
		String sonuc = icPaket.get("cevap").getAsString();

		System.out.println("Modelin cevabı: " + sonuc);

	}

}
