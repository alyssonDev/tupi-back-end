package mobi.audax.base.api.asaas.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import mobi.audax.base.api.asaas.service.commons.AsaasConfiguration;
import mobi.audax.base.config.SystemProperties;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import mobi.audax.base.api.asaas.model.cobranca.Cobranca;
import mobi.audax.base.dto.EstornoAsaasDto;

public class Extorno extends AsaasConfiguration {

    public Extorno(SystemProperties systemProperties) {
        super(systemProperties);
    }

    public EstornoAsaasDto realizarExtornoV2(@NotNull Cobranca cobranca, String idAsaasCobranca) throws IOException, InterruptedException {
        var url = super.properties.getEstornoUrl();
        var token = super.properties.getAsaasToken();

        var json = new JSONObject();
        json.put("value", cobranca.getValue());
        json.put("description", "Estorno de passageiro.");

        var request = HttpRequest.newBuilder().uri(URI.create(url.replaceAll("id", idAsaasCobranca)))
                .header("Content-Type", "application/json").header("access_token", token)
                .method("POST", HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        var estorno = new EstornoAsaasDto();
        var jsonResposta = new JSONObject(response.body());
        estorno.setStatus(response.statusCode());
        if (response.statusCode() == 200) {
            var refunds = jsonResposta.getJSONArray("refunds");
            if (refunds.length() > 0) {
                var value = refunds.getJSONObject(0).optDouble("value");
                var comprovante = refunds.getJSONObject(0).optString("transactionReceiptUrl");
                estorno.setComprovante(comprovante);
                estorno.setValor(value);
            }
            estorno.setMensagem("Estorno efetuado com sucesso.");
            estorno.setEstornoId(jsonResposta.getString("id"));
            estorno.setEstornado(true);
        }
        return estorno;
    }
}
