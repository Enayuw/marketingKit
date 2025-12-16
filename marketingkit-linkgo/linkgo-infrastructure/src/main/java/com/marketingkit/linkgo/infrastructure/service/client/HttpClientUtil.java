package com.marketingkit.linkgo.infrastructure.service.client;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultConnectionKeepAliveStrategy;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP Client Utility Class
 */
@Service
@Slf4j
public class HttpClientUtil {

    private static final PoolingHttpClientConnectionManager HTTP_CLIENT_POOL = new PoolingHttpClientConnectionManager();
    private static final String CHARSET_UTF8 = "UTF-8";
    private static final int SOCKET_TIMEOUT = 10000;
    private static final int CONNECT_TIMEOUT = 5000;
    private static final int CONNECTION_REQUEST_TIMEOUT = 5000;
    private final HttpClient httpClient;

    static {
        HTTP_CLIENT_POOL.setMaxTotal(5000);
        HTTP_CLIENT_POOL.setDefaultMaxPerRoute(500);
        HTTP_CLIENT_POOL.setValidateAfterInactivity(5000);
    }
    
    public HttpClientUtil() {
        httpClient = HttpClientBuilder.create()
                .setConnectionManager(HTTP_CLIENT_POOL).setKeepAliveStrategy(new DefaultConnectionKeepAliveStrategy() {
                    @Override
                    public long getKeepAliveDuration(final HttpResponse response, final HttpContext context) {
                        long keepAlive = super.getKeepAliveDuration(response, context);
                        if (keepAlive == -1) {
                            keepAlive = 5000;
                        }
                        return keepAlive;
                    }
                })
                .evictIdleConnections(20, TimeUnit.SECONDS).build();
    }

    
    /**
     * Send POST request
     *
     * @param jsonParam JSON parameter string
     * @param url       Target URL
     * @return Map containing HTTP status code and response content
     */
    public HashMap<String, String> sendPostRequest(String jsonParam, String url) {
        HttpPost post = new HttpPost(url);
        try {
            HttpEntity requestEntity = new StringEntity(jsonParam, CHARSET_UTF8);
            post.setEntity(requestEntity);
            post.setHeader("Content-Type", "application/json");
            return executeRequest(post);
        } catch (Exception e) {
            log.error("POST request exception url={} param={}", url, jsonParam, e);
            HashMap<String, String> result = new HashMap<>();
            result.put("httpcode", "-1");
            result.put("content", e.getMessage());
            return result;
        }
    }
    
    /**
     * Send GET request
     *
     * @param url Target URL
     * @return Map containing HTTP status code and response content
     */
    public Map<String, String> sendGetRequest(String url) {
        HttpGet get = new HttpGet(url);
        try {
            return executeRequest(get);
        } catch (Exception e) {
            log.error("GET request exception url={}", url, e);
            Map<String, String> result = new HashMap<>();
            result.put("httpcode", "-1");
            result.put("content", e.getMessage());
            return result;
        }
    }
    
    /**
     * Execute HTTP request
     *
     * @param request HTTP request
     * @return Response result
     * @throws IOException IO exception
     */
    private HashMap<String, String> executeRequest(HttpRequestBase request) throws IOException {
        HashMap<String, String> result = new HashMap<>();
        RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(SOCKET_TIMEOUT)
                .setConnectTimeout(CONNECT_TIMEOUT)
                .setConnectionRequestTimeout(CONNECTION_REQUEST_TIMEOUT)
                .build();
        request.setConfig(requestConfig);
        
        try {
            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();
            result.put("httpcode", String.valueOf(statusCode));
            
            if (response.getEntity() != null) {
                String responseContent = EntityUtils.toString(response.getEntity(), CHARSET_UTF8);
                result.put("content", responseContent);
            } else {
                result.put("content", "");
            }
            
            return result;
        } finally {
            request.releaseConnection();
        }
    }
    
}
