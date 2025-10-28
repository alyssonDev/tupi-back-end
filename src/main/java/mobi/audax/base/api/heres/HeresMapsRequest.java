package mobi.audax.base.api.heres;

import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class HeresMapsRequest {
	private static final String heresMapsUrl = "https://route.ls.hereapi.com/routing/7.2/calculateroute.json";
	private static final String apiKey = "Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM";

	@Nullable
	public static JSONObject timeBetweenWaypoints(String requests) {
		var url = heresMapsUrl + "?apiKey=" + apiKey + "&mode=fastest;carHOV;traffic:enabled" + requests;
		System.out.println("URL: " + url);
		var response = doGet(url);
		if (response != null) {
			return new JSONObject(response);
		} else {
			return null;
		}
	}

	public static int getTravelTime(JSONObject response) {
		var time = 0;
		if (response != null) {
			var optResponse = response.optJSONObject("response");
			if (optResponse != null) {
				var optRoute = optResponse.optJSONArray("route");
				if (optRoute != null) {
					var optTravel = optRoute.optJSONObject(0);
					if (optTravel != null) {
						var optSummary = optTravel.optJSONObject("summary");
						if (optSummary != null) {
							time = optSummary.optInt("travelTime");
						}
					}
				}
			}

		}
		return time;
	}

	public static int getTravelDistance(JSONObject response) {
		var distance = 0;
		if (response != null) {
			var optResponse = response.optJSONObject("response");
			if (optResponse != null) {
				var optRoute = optResponse.optJSONArray("route");
				if (optRoute != null) {
					var optTravel = optRoute.optJSONObject(0);
					if (optTravel != null) {
						var optSummary = optTravel.optJSONObject("summary");
						if (optSummary != null) {
							distance = optSummary.optInt("distance");
						}
					}
				}
			}
		}
		return distance;
	}

	@Nullable
	private static String doGet(String urlLink) {
		HttpsURLConnection connection = null;
		try {

			var url = new URL(urlLink);

			connection = (HttpsURLConnection) url.openConnection();
			connection.setRequestMethod("POST");
			connection.setRequestProperty("charset", "utf-8");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			String resultado;
			try (InputStream in = new BufferedInputStream(connection.getInputStream())) {
				resultado = IOUtils.toString(in, StandardCharsets.UTF_8);

				var statusCode = connection.getResponseCode();
				System.out.println("Retorno do servidor - " + statusCode);
				if (statusCode == 429) {
					return doGet(urlLink);
				}
			}
			return resultado;
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		return null;
	}

}
