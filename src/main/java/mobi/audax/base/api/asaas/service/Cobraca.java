package mobi.audax.base.api.asaas.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import mobi.audax.base.api.asaas.service.commons.AsaasConfiguration;
import mobi.audax.base.config.SystemProperties;
import org.json.JSONObject;

import com.fasterxml.jackson.databind.ObjectMapper;

import mobi.audax.base.api.asaas.model.cobranca.Cobranca;

public class Cobraca extends AsaasConfiguration {

    public Cobraca(SystemProperties systemProperties) {
        super(systemProperties);
    }

    public JSONObject novo(Cobranca cobranca) throws IOException, InterruptedException {
        var url = super.properties.getCobrancaUrl();
        var token = super.properties.getAsaasToken();

        var request = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Content-Type", "application/json").header("access_token", token)
                .method("POST", HttpRequest.BodyPublishers.ofString(new ObjectMapper().writeValueAsString(cobranca)))
                .build();

        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        return new JSONObject(response.body());
    }

}
