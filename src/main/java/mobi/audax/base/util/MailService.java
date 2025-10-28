package mobi.audax.base.util;

import java.io.DataOutputStream;
import java.net.URL;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;
import org.simplejavamail.api.email.Email;

/**
 * Código resolvido através de http://www.simplejavamail.org/
 *
 * @version 2020-04-03
 * @author Weibson Santos
 */
public class MailService {

    public MailService() throws Exception {
    }

    public void enviarEmail(Email email) throws Exception {
        var statusCode = this.POST(email);
        System.out.println("Comunicação com o microserviço de e-mail: " + statusCode);
    }

    public static boolean isValidEmailAddress(String email) {
        var result = true;
        try {
            var emailAddr = new InternetAddress(email);
            emailAddr.validate();
        } catch (AddressException ex) {
            result = false;
        }
        return result;
    }

    private int POST(Email email) {
        HttpsURLConnection connection = null;
        try {
            //Create connection
            var url = new URL("https://servicemail.audax.mobi/api/sendmail");
            connection = (HttpsURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Basic YXVkYXg6M31uTlkqK2JKQEckPFhiMg==");
            connection.setUseCaches(false);
            connection.setDoInput(true);
            connection.setDoOutput(true);

            var json = new JSONObject();
            json.put("remetente", "contato@audax.mobi"); // fixo
            json.put("destinatario", email.getRecipients().get(0).getAddress());
            json.put("corpo", email.getHTMLText());
            json.put("assunto", email.getSubject());
            if (email.getRecipients().size() > 1) {
                var copias = new JSONArray();
                for (int i = 1; i < email.getRecipients().size(); i++) {
                    copias.put(email.getRecipients().get(i).getAddress());
                }
                json.put("copias", copias);
            }

            System.out.println("JSON SEND -> " + json.toString());

            var bytes = json.toString().getBytes("UTF-8");

            connection.setRequestProperty("Content-Length", Integer.toString(bytes.length));
            try ( DataOutputStream wr = new DataOutputStream(connection.getOutputStream())) {
                wr.write(bytes, 0, bytes.length);
                wr.flush();
            }

            return connection.getResponseCode();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public String recoveryHtmlData(String token) {
        return "<html>"
                + ""
                + "<head>"
                + "  <title>Recuperação de senha</title>"
                + "  <meta charset=\"UTF-8\">"
                + "</head>"
                + "<body>"
                + "  <div dir=\"ltr\" style=\"margin:0; padding:0; background-color:#ffffff\">"
                + "    <table cellspacing=\"0\" cellpadding=\"0\" width=\"100%;\" id=\"x_email_table\" border=\"0\" style=\"border-collapse:collapse\">"
                + "      <tbody>"
                + "        <tr>"
                + "          <td id=\"x_email_content\" style=\" font-family: 'Source Sans Pro', sans-serif; background:#ffffff\">"
                + "            <table cellspacing=\"0\" cellpadding=\"0\" width=\"100%\" style=\"border-collapse:collapse\">"
                + "              <tbody>"
                + "                <tr style=\"\">"
                + "                  <td height=\"20\" colspan=\"3\" style=\"line-height:20px\">&nbsp;</td>"
                + "                </tr>"
                + "                <tr>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                  <td style=\"\">"
                + "                    <table cellspacing=\"0\" cellpadding=\"0\" width=\"100%\" style=\"border-collapse:collapse\">"
                + "                      <tbody>"
                + "                        <tr>"
                + "                          <td width=\"100%\" style=\"\">"
                + "                            <h3 style=\"margin:0\">" + Constants.APP_NAME + "</h3>"
                + "                          </td>"
                + "                        </tr>"
                + "                        <tr style=\"border-bottom:solid 1px #e5e5e5\">"
                + "                          <td height=\"16\" colspan=\"3\" style=\"line-height:16px\">&nbsp;</td>"
                + "                        </tr>"
                + "                      </tbody>"
                + "                    </table>"
                + "                  </td>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                </tr>"
                + "                <tr>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                  <td style=\"\">"
                + "                    <table cellspacing=\"0\" cellpadding=\"0\" width=\"100%\" style=\"border-collapse:collapse\">"
                + "                      <tbody>"
                + "                        <tr style=\"\">"
                + "                          <td height=\"28\" style=\"line-height:28px\">&nbsp;</td>"
                + "                        </tr>"
                + "                        <tr>"
                + "                          <td style=\"\">"
                + "                            <span style=\" font-family: 'Source Sans Pro', sans-serif; font-size:17px; line-height:21px; color:#141823\">"
                + "                              <p>Alguém solicitou recentemente para redefinir sua senha no " + Constants.APP_NAME + ".</p>"
                + "                              <p><a href=\"" + Constants.recoveryUrl(token) + "\" target=\"_blank\" style=\"color:rgb(38,120,214); text-decoration:none\">Alterar senha</a></p>"
                + "                              <div><span style=\"color:#333333; font-weight:bold\">Não solicitou alteração?</span></div>"
                + "                              Se você não solicitou a alteração de sua senha, desconsidere este e-mail."
                + "                            </span>"
                + "                          </td>"
                + "                        </tr>"
                + "                        <tr style=\"\">"
                + "                          <td height=\"14\" style=\"line-height:14px\">&nbsp;</td>"
                + "                        </tr>"
                + "                      </tbody>"
                + "                    </table>"
                + "                  </td>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                </tr>"
                + "                <tr>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                  <td style=\"\">"
                + "                    <table cellspacing=\"0\" cellpadding=\"0\" width=\"100%\" style=\"border-collapse:collapse\">"
                + "                      <tbody>"
                + "                        <tr style=\"\">"
                + "                          <td height=\"2\" colspan=\"3\" style=\"line-height:2px\">&nbsp;</td>"
                + "                        </tr>"
                + "                        <tr>"
                + "                          <td class=\"x_mb_blk\" style=\"\">"
                + "                          </td>"
                + "                          <td width=\"100%\" class=\"x_mb_hide\" style=\"\"></td>"
                + "                        </tr>"
                + "                      </tbody>"
                + "                    </table>"
                + "                  </td>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                </tr>"
                + "                <tr>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                  <td style=\"\">"
                + "                    <table cellspacing=\"0\" cellpadding=\"0\" width=\"100%\" style=\"border-collapse:collapse\">"
                + "                      <tbody>"
                + "                        <tr style=\"border-top:solid 1px #e5e5e5\">"
                + "                          <td height=\"16\" style=\"line-height:16px\">&nbsp;</td>"
                + "                        </tr>"
                + "                        <tr>"
                + "                          <td style=\"font-family: 'Source Sans Pro', sans-serif; font-size:11px; color:#aaaaaa; line-height:16px\">"
                + "                            Essa mensagem foi enviada via " + Constants.APP_NAME + ".<br>"
                + "                          </td>"
                + "                        </tr>"
                + "                      </tbody>"
                + "                    </table>"
                + "                  </td>"
                + "                  <td width=\"15\" style=\"display:block; width:15px\">&nbsp;&nbsp;&nbsp;</td>"
                + "                </tr>"
                + "                <tr style=\"\">"
                + "                  <td height=\"20\" colspan=\"3\" style=\"line-height:20px\">&nbsp;</td>"
                + "                </tr>"
                + "              </tbody>"
                + "            </table>"
                + "          </td>"
                + "        </tr>"
                + "      </tbody>"
                + "    </table>"
                + "  </div>"
                + "</body>"
                + "</html>";
    }

}
