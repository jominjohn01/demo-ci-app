package com.example;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.commons.text.StringSubstitutor;

public class App {
    static String greeting(String name) {
        StringSubstitutor sub = new StringSubstitutor(Map.of("name", name));
        return sub.replace("Hello ${name} from the CI/CD pipeline\n");
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8085), 0);
        server.createContext("/", ex -> {
            byte[] body = greeting("world").getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            try (var os = ex.getResponseBody()) { os.write(body); }
        });
        server.start();
    }
}
