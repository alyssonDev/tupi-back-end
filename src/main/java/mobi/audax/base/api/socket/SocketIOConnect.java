package mobi.audax.base.api.socket;

import io.socket.client.IO;
import io.socket.client.Socket;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.WebSocket;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.net.ssl.*;
import javax.servlet.ServletContext;
import java.io.File;
import java.security.cert.X509Certificate;

public enum SocketIOConnect {

    INSTANCE;

    private Socket socket;

    public void start(ServletContext context) {
        try {
            var fileSocket = new File(context.getRealPath("/") + "/app/", "socket.js");
            if (fileSocket.exists()) {
                var command = new StringBuilder()
                        .append("node ")
                        .append(System.getProperty("catalina.home"))
                        .append("/webapps/ROOT/node/app.js")
                        .toString();

                System.out.println("cmd -> " + command);
                Runtime.getRuntime().exec(command);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Nullable
    public synchronized Socket get() {
        try {
            if (socket == null || !socket.connected()) {

                var trustManager = getTrustManager();
                var sslContext = createSSLContext(trustManager);
                var myHostnameVerifier = getMyHostnameVerifier();
                var okHttpClient = new OkHttpClient.Builder()
                        .hostnameVerifier(myHostnameVerifier)
                        .sslSocketFactory(sslContext.getSocketFactory(), trustManager)
                        .build();

                IO.setDefaultOkHttpWebSocketFactory((WebSocket.Factory) okHttpClient);
                IO.setDefaultOkHttpCallFactory((Call.Factory) okHttpClient);

                var options = new IO.Options();
                options.callFactory = (Call.Factory) okHttpClient;
                options.webSocketFactory = (WebSocket.Factory) okHttpClient;

                options.transports = new String[]{"websocket"};

                socket = IO.socket("http://localhost:3900", options);

                //socket.on(Socket.EVENT_CONNECT_ERROR, (Object... args) -> System.out.println("ERROR"));
                socket.on(Socket.EVENT_CONNECT, (Object... args) -> System.out.println("Conectado"))
                        .on("ocr", (Object... args) -> {
                            socket.emit("ocr", args);
                            socket.disconnect();
                        }).on(Socket.EVENT_DISCONNECT, (Object... args) -> System.out.println("Desconectado"));

                socket.connect();
            }

            return socket;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @NotNull
    @Contract(pure = true)
    public static HostnameVerifier getMyHostnameVerifier() {
        return (String s, SSLSession sslSession) -> true;
    }

    @NotNull
    @Contract(value = " -> new", pure = true)
    public static X509TrustManager getTrustManager() {
        return new X509TrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return new java.security.cert.X509Certificate[]{};
            }

            @Override
            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        };
    }

    @Nullable
    public static SSLContext createSSLContext(X509TrustManager trustManager) {
        try {
            var trustAllCerts = new TrustManager[]{trustManager};
            var sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            return sc;
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }

}
