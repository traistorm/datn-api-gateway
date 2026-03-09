package vnpt.tech.config;

import static vnpt.tech.utils.Constant.*;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import vnpt.tech.config.ApplicationProperties.BaseUrl;

@Component
@EnableConfigurationProperties(ApplicationProperties.class)
public class CoreFilterFactory extends AbstractGatewayFilterFactory<CoreFilterFactory.Config> {
    private static final Logger logger = LoggerFactory.getLogger(CoreFilterFactory.class);
    private final BaseUrl baseUrl;
    private Set<String> whitelist;
    private String privateKey;
    private String privateToken;

    public CoreFilterFactory(ApplicationProperties applicationProperties) {
        super(Config.class);
        this.baseUrl = applicationProperties.getBaseUrl();
        this.whitelist = applicationProperties.getWhitelist();
        this.privateKey = applicationProperties.getPrivateKey();
        this.privateToken = applicationProperties.getPrivateToken();
    }

    /**
     * Thực hiện validate token trước khi gọi api vào dac_core service
     *
     */
    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            logger.info("Request {}: {}",exchange.getRequest().getURI());
            // internal request, auth by private key
            List<String> clientPrivateKey = exchange.getRequest().getHeaders().get(AUTH_HEADER_PRIVATE_KEY);
            if(clientPrivateKey !=null && !privateKey.isEmpty()){
                if(clientPrivateKey.get(0).equals(privateKey)){
                    exchange.mutate().request(
                                    exchange.getRequest().mutate()
                                            .header(AUTH_HEADER_STRING, AUTH_TOKEN_PREFIX +" " + privateToken)
                                            .build())
                            .build();
                    return chain.filter(exchange);
                }
            }

            if(!config.isPreFilter()
                || isWhitelist(exchange.getRequest().getPath().toString())) {       // by pass whitelist
                return chain.filter(exchange);
            }


            // auth by jwt token
//            String urlValidateToken = baseUrl.getDacAuth() + config.getUrlValidateToken();
//            List<String> headers = exchange.getRequest().getHeaders().get(AUTH_HEADER_STRING);
//            String token = null;
//
//            if(headers != null && !headers.isEmpty()) {
//                token = headers.get(0).substring(AUTH_TOKEN_PREFIX.length());
//            }
//            try {
//                Map<String, String> response = RequestUtils.executeRequest(urlValidateToken, "POST", token, null, null);
//                String status = response.get("status");
//                if(StringUtils.isEmpty(status) || !status.equals("200")) {
//                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
//                    return exchange.getResponse().setComplete();
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
            return chain.filter(exchange);
        };
    }

    private Boolean isWhitelist(String path){
        for(String validPath: whitelist){
            if(path.startsWith(validPath)){
                return true;
            }
        }
        return false;
    }

    public static class Config {
        private String urlValidateToken;
        private boolean preFilter;

        public Config() {
        }

        public Config(String urlValidateToken, boolean preFilter) {
            this.urlValidateToken = urlValidateToken;
            this.preFilter = preFilter;
        }

        public boolean isPreFilter() {
            return preFilter;
        }

        public void setPreFilter(boolean preFilter) {
            this.preFilter = preFilter;
        }

        public String getUrlValidateToken() {
            return urlValidateToken;
        }

        public void setUrlValidateToken(String urlValidateToken) {
            this.urlValidateToken = urlValidateToken;
        }
    }
}
