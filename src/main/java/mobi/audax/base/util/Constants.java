/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.util;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import io.jsonwebtoken.security.Keys;

/**
 *
 * @author links
 */
public class Constants {

    public static final SecretKey CHAVE = Keys.hmacShaKeyFor("4ap[9yb1W)HL0-|5P-Lkqu=uw.;_tC#&uOqO7WLm}@k%{oA;0O/4eU'i,i^8hb5#".getBytes(StandardCharsets.UTF_8));
    public static final String HeresMapsKey = "Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM";
    public static final String GOOGLE_SERVER_API_KEY = "AAAARdmaAPU:APA91bEDyH1_1W4g9PAYJKTFF2h37hJ_hFsSRQb6Mig5w1LZSaBBPaVuKUr29x0tm6COQtemdoLJr-mnxlhCKzRsZra8PmBeCnIQGzqi75QgnnnHWSg6_NwXPMCNI8LWc3GziiCH69tl";

    public static final String APP_NAME = "TUPI";
    public static final String APP_EMAIL = "contato@audax.mobi";

    public static String recoveryUrl(String token) {
        return "https://tupiondemand.com.br/web/recovery?token=" + token;
    }

}
