import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.util.concurrent.atomic.AtomicReference;

public class ConnectivityTest {

    @Test
    @Order(20)
    @Tag("ui")
    @Tag("negativo")
    void testTimeoutComHttpURLConnection() {
        String url = "http://10.255.255.1:7000/api/items"; // IP reservado para TIMEOUT

        AtomicReference<HttpURLConnection> conn = new AtomicReference<>();

        Assertions.assertThrows(SocketTimeoutException.class, () -> {
            URL u = new URL(url);
            conn.set((HttpURLConnection) u.openConnection());
            conn.get().setConnectTimeout(1500); // timeout de conexão
            conn.get().setReadTimeout(1500);    // timeout de leitura

            conn.get().setRequestMethod("GET");
            conn.get().getInputStream(); // dispara timeout
        });
    }

    @Test
    @Order(21)
    @Tag("ui")
    @Tag("negativo")
    void testFalhaDeRedeConexaoRecusada() {
        String url = "http://localhost:9999/api/items"; // porta sem servidor rodando

        Assertions.assertThrows(ConnectException.class, () -> {
            URL u = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);

            conn.setRequestMethod("GET");
            conn.getInputStream(); // dispara ConnectException
        });
    }

    @Test
    @Order(22)
    void testCreateTimeout() {
        String url = "http://10.255.255.1:7000/api/items";

        Assertions.assertThrows(SocketTimeoutException.class, () -> {
            URL u = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();

            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);

            conn.getOutputStream().write("{\"nome\":\"Teste\"}".getBytes());
            conn.getInputStream();
        });
    }
}
