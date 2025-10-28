package mobi.audax.base.action;

import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.PagbankCardEncrypt;
import mobi.audax.base.util.LogUtil;
import mobi.audax.base.util.Util;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.json.JSONObject;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Getter
@Setter
@Component
public class PagbankUtilAction extends GenericAction {

    @Autowired
    private SystemProperties systemProperties;


    @Action(value = "encryptCardPagbank")
    public void encryptCard() {
        try {
            var jsonRequest = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);
            var jsonObject = new JSONObject(jsonRequest);

            var entity = PagbankCardEncrypt.builder()
                    .expMonth(jsonObject.getString("expMonth"))
                    .expYear(jsonObject.getString("expYear"))
                    .holder(jsonObject.getString("holder"))
                    .number(jsonObject.getString("number"))
                    .securityCode(jsonObject.getString("securityCode"))
                    .publicKey(jsonObject.getString("publicKey"))
                    .uuid(jsonObject.getString("uuid"))
                    .build();

            var html = Util.inputStreamToString(getClass().getClassLoader().getResourceAsStream("html/encrypt.sample.html"));
            html = html.replace("@publicKey", entity.getPublicKey())
                    .replace("@holder", entity.getHolder())
                    .replace("@number", entity.getNumber())
                    .replace("@expMonth", entity.getExpMonth())
                    .replace("@expYear", entity.getExpYear())
                    .replace("@securityCode", entity.getSecurityCode())
                    .replace("@uuid", entity.getUuid())
                    .replace("@url", this.systemProperties.getPagbankEncryptCardStore());


            var path = new File(request.getServletContext().getRealPath("/") + "/web/pagbank/");
            var file = new File(path, entity.getUuid() + ".html");
            FileUtils.write(file, html, StandardCharsets.UTF_8);



            System.setProperty("java.awt.headless", "true");
            System.setProperty("webdriver.chrome.driver", systemProperties.getChromeDriver());

            var url = systemProperties.getPagbankEncryptCardPath() +  entity.getUuid() + ".html";

            var options = new ChromeOptions();
            options.addArguments("--headless", "disable-gpu", "no-sandbox", "window-size=1980,1080");
            var driver = new ChromeDriver(options);
            driver.get(url);
            Thread.sleep(1000L);
            driver.close();
            driver.quit();


            this.garbageCollector(path);

        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro ao tentar recuperar a sua senha. Causa: " + e.getMessage());
        }
    }


    @Action(value = "encryptCardStorePagbank")
    public void encryptCardStore() {
        try {
            var ecs = request.getParameter("ecs");
            var uuid = request.getParameter("uuid");

            LogUtil.out("ecs -> " + ecs, getClass());
            LogUtil.out("uuid -> " + uuid, getClass());

            var path = new File(request.getServletContext().getRealPath("/") + "/tmp/");
            if (!path.exists()) {
                FileUtils.forceMkdir(path);
            }
            LogUtil.out(path.getAbsolutePath(), getClass());
            this.garbageCollector(path); // por segurança apagamos arquivos antigos.

            var file = new File(path, uuid);
            FileUtils.write(file, ecs, StandardCharsets.UTF_8);
        } catch (Exception e) {
            LogUtil.out(e, getClass());
        }
    }

    /**
     * Função responsável por apagar os arquivos de um diretório onde a idade do arquivo for mais velha que 5min.
     * @param directory {@link File}
     */
    private void garbageCollector(File directory) {
        try {
            var files = directory.listFiles();
            if (files != null) {
                var currentTimeMillis = System.currentTimeMillis();
                var fiveMinutesAgo = currentTimeMillis - (5 * 60 * 1000);
                for (var file : files) {
                    if (file.isFile() && file.lastModified() < fiveMinutesAgo) {
                        FileUtils.deleteQuietly(file);
                    }
                }
            }
        } catch (Exception e) {
            LogUtil.out(e, getClass());
        }
    }

    @Override
    public void prepare() throws Exception {
    }

    @Override
    public void setServletRequest(HttpServletRequest hsr) {
        GenericAction.request = hsr;
    }

    @Override
    public void setServletResponse(HttpServletResponse hsr) {
        GenericAction.response = hsr;
    }


}
