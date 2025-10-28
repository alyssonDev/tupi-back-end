/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.api.storage;

import java.io.IOException;
import java.util.*;

import mobi.audax.base.util.Util;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Credentials;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Route;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author links
 */
public class StorageUtils {

    private final String CONTAINER = "tupi";
    private final String CLIENT = System.getProperty("user.name");
    private final String REST = "https://storage.audax.mobi/";
    private final String STORAGE_PATH = "https://stgaudax01.blob.core.windows.net/" + CONTAINER + "/";

    private final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final String user = "7Gc9mAtrtEjuzZBfdxP2Z3MX6YUq7cbYMz8G8PZ4Zqtx4sabwt6wgZCvWzuGwHxp";
    private final String pass = "N8tpz3SgT7RBEHD7fh6AWAPJF4vyEAexsMB2tJxPbacEUsGAs5PK7mwBQXPEDQCR";

    private int year = Calendar.getInstance().get(Calendar.YEAR);

    public StorageUtils withYear(int year) {
        this.year = year;
        return this;
    }

    /**
     * Função envia para o s3 um arquivo em base64 e retorna o endereço onde o arquivo está salvo.
     *
     * @param data String(base64) arquivo codificado em base64
     * @param extensao String extensão do arquivo
     * @return Endereço absoluto do arquivo no s3
     */
    public String storage(String data, String extensao) {
        if (StringUtils.isBlank(data)) {
            return null;
        }

        var arquivos = this.save(List.of(data), Collections.singletonList(extensao));
        if (arquivos == null || arquivos.isEmpty()) {
            return null;
        } else {
            return arquivos.get(0);
        }
    }

    /**
     * Envia uma lista de arquivos e retorna os arquivos separados por vírgula
     *
     * @param datas List arquivo codificado em base64
     * @param extensaos List extensões
     * @return Endereço absoluto dos arquivos s3
     */
    public String storage(List<String> datas, List<String> extensaos) {
        var arquivos = this.save(datas, extensaos);
        if (arquivos == null || arquivos.isEmpty()) {
            return null;
        } else {
            var builder = new StringBuilder();
            arquivos.forEach(arquivo -> {
                if (builder.length() > 0) {
                    builder.append(",");
                }
                builder.append(arquivo);
            });
            return builder.toString();
        }
    }

    private List<String> save(List<String> datas, List<String> extensaos) {
        try {
            if (datas == null || datas.isEmpty()) {
                return null;
            }

            var arquivos = new ArrayList<String>();
            var blobs = new JSONArray();

            for (var i = 0; i < datas.size(); i++) {
                var data = datas.get(i);
                if (StringUtils.isNotBlank(data)) {
                    var randname = DigestUtils.md5Hex(Util.randInt(0, 1000) + "_" + Calendar.getInstance().getTimeInMillis()) + extensaos.get(i);
                    var blob = new JSONObject();
                    blob.put("name", randname);
                    blob.put("base64", data);
                    blobs.put(blob);

                    arquivos.add(STORAGE_PATH + CLIENT + "/" + year + "/" + randname);
                }
            }
            if (blobs.isEmpty()) {
                return null;
            }

            var json = new JSONObject();
            json.put("container", this.CONTAINER);
            json.put("client", CLIENT);
            json.put("year", this.year);
            json.put("blobs", blobs);

            var request = new Request.Builder()
                    .url(REST + "storage/blob")
                    .post(RequestBody.create(json.toString(), JSON))
                    .addHeader("accept", "application/json")
                    .build();

            var client = new OkHttpClient.Builder()
                    .authenticator((Route route, Response rspns) -> rspns.request()
                            .newBuilder()
                            .header("Authorization", Credentials.basic(user, pass))
                            .build())
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException ioe) {
                }

                @Override
                public void onResponse(Call call, Response rspns) throws IOException {

                    if (rspns.code() == 201) {
                        var jresponse = new JSONObject(rspns.body().string());
                        System.out.println("Arquivo criado com sucesso: " + jresponse.getJSONArray("blobs").getJSONObject(0).getString("url"));
                    } else {
                        System.out.println("S3 return status code -> " + rspns.code());
                        System.out.println(rspns.body() != null ? rspns.body().string() : "");
                    }

                }
            });

            return arquivos;
        } catch (Exception e) {
            return null;
        }
    }

}
