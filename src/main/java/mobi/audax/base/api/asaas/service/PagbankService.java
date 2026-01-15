package mobi.audax.base.api.asaas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.pagbank.CobrancaPagbank;
import mobi.audax.base.dto.pagbank.CobrancaPixPagbank;
import mobi.audax.base.util.EncryptorAesGcmPassword;
import mobi.audax.base.util.LogUtil;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletContext;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PagbankService {

    private static final String CONTENT_TYPE = "application/json";

    private final SystemProperties properties;
    private final EncryptorAesGcmPassword encryptor;

    public PagbankService(final SystemProperties properties, EncryptorAesGcmPassword encryptor) {
        this.properties = properties;
        this.encryptor = encryptor;
    }

    /**
     * Função responsável por obter o token para a cobrança do PIX.
     * Se existir um token válido ele usa o token, caso contrário solicita um novo.
     *
     * @return String
     */
    private String getToken() {
        try {
            var request = HttpRequest.newBuilder(URI.create(properties.getPagbankPublicKeyUrl()))
                    .header("Content-Type", CONTENT_TYPE)
                    .header("Authorization", "Bearer " + properties.getPagbankToken())
                    .method("GET", HttpRequest.BodyPublishers.noBody())
                    .build();

            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            var body = response.body();
            if (StringUtils.isBlank(body)) {
                return this.createToken();
            } else {
                var json = new JSONObject(body);
                return json.getString("public_key");
            }
        } catch (IOException | InterruptedException e) {
            LogUtil.out(e, getClass());
        }
        return null;
    }

    /**
     * Função responsável por obter o token para a cobrança do PIX
     *
     * @return String
     */
    @Nullable
    private String createToken() {
        try {
            var request = HttpRequest.newBuilder(URI.create(properties.getPagbankPublicKeyUrl()))
                    .header("Content-Type", CONTENT_TYPE)
                    .header("Authorization", "Bearer " + properties.getPagbankToken())
                    .method("POST", HttpRequest.BodyPublishers.noBody())
                    .build();

            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            var json = new JSONObject(response.body());
            return json.getString("public_key");
        } catch (IOException | InterruptedException e) {
            LogUtil.out(e, getClass());
        }
        return null;
    }

    /**
     * Função responsável por criptografar o cartão de crédito do usuário.
     *
     * @return String
     */
    public String encryptCard(ServletContext context, String number, String cvv, String expMonth, String expYear, String holder) {
        try {
            var uuid = UUID.randomUUID().toString();

            var json = new JSONObject();
            json.put("publicKey", this.getToken());
            json.put("holder", holder);
            json.put("number", number);
            json.put("securityCode", cvv);
            json.put("expMonth", expMonth);
            json.put("expYear", expYear);
            json.put("uuid", uuid);

            var request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.getPagbankEncryptCardUrl()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + properties.getPagbankToken())
                    .method("POST", HttpRequest.BodyPublishers.ofString(json.toString()))
                    .build();
            HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

            Thread.sleep(1500L);

            var file = new File(context.getRealPath("/") + "/tmp/" + uuid);
            return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        } catch (IOException | InterruptedException e) {
            LogUtil.out(e, getClass());
        }
        return null;
    }

    /**
     * Função responsável por criar uma solicitação de cobrança no pagbank e retornar os dados de pagamento para o PIX
     *
     * @param input {@link CobrancaPagbank}
     * @return JSONObject
     */
    public JSONObject criarCobrancaPix(CobrancaPixPagbank input) {
        try {
            var url = properties.getPagbankCobrancaPixUrl();

            var data = new ObjectMapper().writeValueAsString(input);

            if (properties.isDebugMode()) {
                LogUtil.out("PIX Request → → → → → → ", getClass());
                LogUtil.out(url, getClass());
                LogUtil.out(data, getClass());
                LogUtil.out("PIX Request ← ← ← ← ← ← ", getClass());
            }

            var request = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "Bearer " + properties.getPagbankToken())
                    .POST(HttpRequest.BodyPublishers.ofString(data))
                    .build();

            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            var bodyResponse = response.body();
            if (properties.isDebugMode()) {
                LogUtil.out("PIX Response → → → → → → ", getClass());
                LogUtil.out(bodyResponse, getClass());
                LogUtil.out("PIX Response ← ← ← ← ← ← ", getClass());
            }
            return new JSONObject(bodyResponse);
        } catch (IOException | InterruptedException e) {
            LogUtil.out(e, getClass());
        }
        return null;
    }

    /**
     * Função responsável por criar uma solicitação de cartão de crédito ou débito
     *
     * @param input    {@link CobrancaPagbank}
     * @param isCredit boolean informativo se a cobrança será em cartão de crédito (true) ou débito (false)
     * @return JSONObject
     */
    public JSONObject criarCobrancaCartao(CobrancaPagbank input, boolean isCredit) {
        try {
            var url = properties.getPagbankCobrancaCartaoCreditUrl();
            if (!isCredit) {
                url = properties.getPagbankCobrancaCartaoDebitUrl();
            }

            input.getPaymentMethod().setCapture(true);
            if (properties.isDebugMode()) {
                LogUtil.out("Card Request → → → → → → ", getClass());
                LogUtil.out(url, getClass());
                LogUtil.out("Body da requisição:", getClass());
                LogUtil.out(new ObjectMapper().writeValueAsString(input), getClass());
                LogUtil.out("Card Request ← ← ← ← ← ← ", getClass());
            }

            var request = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + properties.getPagbankToken())
                    .method("POST", HttpRequest.BodyPublishers.ofString(new ObjectMapper().writeValueAsString(input)))
                    .build();

            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            var bodyResponse = response.body();
            if (properties.isDebugMode()) {
                LogUtil.out("Card Response → → → → → → ", getClass());
                LogUtil.out(bodyResponse, getClass());
                LogUtil.out("Card Response ← ← ← ← ← ← ", getClass());
            }
            return new JSONObject(bodyResponse);
        } catch (IOException | InterruptedException e) {
            LogUtil.out(e, getClass());
        }
        return null;
    }

    /**
     * Função responsável por criar uma solicitação de cartão de crédito ou débito
     *
     * @param referencia String id da cobrança
     * @param valor      Integer valor em centavos
     * @return boolean
     */
    public boolean estornarCobranca(String referencia, Integer valor) {
        try {
            var url = String.format(properties.getPagbankCobrancaCancelarUrl(), referencia, valor);
            if (properties.isDebugMode()) {
                LogUtil.out(url, getClass());
            }

            var request = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + properties.getPagbankToken())
                    .method("DELETE", HttpRequest.BodyPublishers.noBody())
                    .build();

            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 202;
        } catch (IOException | InterruptedException e) {
            LogUtil.out(e, getClass());
        }
        return false;
    }

}
