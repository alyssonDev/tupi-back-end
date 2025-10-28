package mobi.audax.base.api.asaas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import mobi.audax.base.api.asaas.model.costumer.Costumers;
import mobi.audax.base.api.asaas.service.commons.AsaasConfiguration;
import mobi.audax.base.config.SystemProperties;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Cliente extends AsaasConfiguration {

	public Cliente(SystemProperties systemProperties) {
		super(systemProperties);
	}

	@NotNull
	@Contract("_ -> new")
	public JSONObject novo(Costumers costumers) throws IOException, InterruptedException {
		var url = super.properties.getClienteUrl();
		var token = super.properties.getAsaasToken();

        var request = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("access_token", token)
                .method("POST", HttpRequest.BodyPublishers.ofString(new ObjectMapper().writeValueAsString(costumers)))
                .build();

		var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
		var body = response.body();
		var statusCode = response.statusCode();

		System.out.println("Retorno do servidor ASAAS: " + statusCode + " -> " + body);
        return new JSONObject(body);
    }
}
