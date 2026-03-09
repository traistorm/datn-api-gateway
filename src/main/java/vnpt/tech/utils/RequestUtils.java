package vnpt.tech.utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestUtils {

    private static final Logger logger = LoggerFactory.getLogger(RequestUtils.class);

    private RequestUtils() {
    }
    public static Map<String, String> executeRequest(String targetURL, String method, String token, String body, String appId)
        throws IOException {
        HttpURLConnection conn = null;
        Map<String, String> responseMap = new HashMap<>();
//        logger.info("targetURL: {}, method: {}, token: {}, body: {}, appId: {}", targetURL, method, token, body, appId);
        try {
            //Create connection
            URL url = new URL(targetURL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Content-Type", "application/json;ty=3");
            conn.setRequestProperty("Accept", "application/json");
            if(token != null) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }
            if(appId != null){
                conn.setRequestProperty("X-M2M-Origin", appId);
                conn.setRequestProperty("X-M2M-RI", "random_number_02");
            }

            conn.setUseCaches(false);
            conn.setDoOutput(true);

            //Send request
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(conn.getOutputStream(), StandardCharsets.UTF_8))) {
                if(body != null) {
                    bw.write(body);
                    bw.flush();
                }
            }

            //Get Response
            StringBuilder response = new StringBuilder(); // or StringBuffer if Java version 5+
            try (InputStream is = conn.getInputStream();
                 BufferedReader rd = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = rd.readLine()) != null) {
                    response.append(line);
                    response.append('\r');
                }
            }
            responseMap.put("status", String.valueOf(conn.getResponseCode()));
            responseMap.put("data", response.toString());
        } catch (Exception e) {
            logger.info("Error when execute POST method, {}", e.getMessage());
            if(conn != null) {
                responseMap.put("status", String.valueOf(conn.getResponseCode()));
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return responseMap;
    }
}
