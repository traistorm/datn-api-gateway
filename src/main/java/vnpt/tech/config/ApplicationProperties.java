package vnpt.tech.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

@ConfigurationProperties(
        prefix = "application",
        ignoreUnknownFields = false
)
public class ApplicationProperties {
    private BaseUrl baseUrl;
    private Set<String> whitelist;
    private String privateKey;
    private String privateToken;

    public ApplicationProperties() {
    }

    public BaseUrl getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(BaseUrl baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Set<String> getWhitelist() {
        return whitelist;
    }

    public void setWhitelist(Set<String> whitelist) {
        this.whitelist = whitelist;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    public String getPrivateToken() {
        return privateToken;
    }

    public void setPrivateToken(String privateToken) {
        this.privateToken = privateToken;
    }

    public static class BaseUrl {
        private String dacAuth;

        public String getDacAuth() {
            return dacAuth;
        }

        public void setDacAuth(String dacAuth) {
            this.dacAuth = dacAuth;
        }
    }
}
