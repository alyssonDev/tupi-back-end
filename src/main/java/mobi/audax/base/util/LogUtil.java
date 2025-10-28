package mobi.audax.base.util;

import org.apache.commons.lang3.exception.ExceptionUtils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class LogUtil {

    /**
     * Função responsável por imprimir o log em console acompanhado da data e hora
     * @param log String
     * @param t Class
     */
    public static void out(String log, Class t) {
        var now = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
        var prefix = t == null ? "" : "[" + t.getSimpleName() + "] ";
        System.out.println(prefix + now + " " + log);
    }

    /**
     * Função responsável por imprimir o log em console acompanhado da data e hora
     * @param log String
     */
    public static void out(String log) {
        out(log, null);
    }

    /**
     * Função responsável por imprimir o log em console acompanahdo de data e hora.
     * @param e Exception
     */
    public static void out(Exception e) {
        out(e, null);
    }

    /**
     * Função responsável por imprimir o log em console acompanahdo de data e hora.
     * @param e Exception
     * @param t Class classe que lançou a exceção
     */
    public static void out(Exception e, Class t) {
        out(ExceptionUtils.getStackTrace(e), t);
    }

}
