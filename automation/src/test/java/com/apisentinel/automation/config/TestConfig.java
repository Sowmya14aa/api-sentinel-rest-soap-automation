package com.apisentinel.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                PROPS.load(is);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load config.properties", ex);
        }
    }

    private TestConfig() {}

    public static String apiBaseUrl() {
        return get("API_BASE_URL", "api.base.url", "http://localhost:8080");
    }

    public static String soapBaseUrl() {
        String explicit = getExplicit("SOAP_BASE_URL");
        if (explicit != null) {
            return explicit;
        }
        String explicitApi = getExplicit("API_BASE_URL");
        if (explicitApi != null) {
            return explicitApi + "/ws";
        }
        return get("SOAP_BASE_URL", "soap.base.url", apiBaseUrl() + "/ws");
    }

    public static String soapWsdlUrl() {
        String explicit = getExplicit("SOAP_WSDL_URL");
        if (explicit != null) {
            return explicit;
        }
        return soapBaseUrl() + "/employees.wsdl";
    }

    public static String soapNamespace() {
        return get("SOAP_NAMESPACE", "soap.namespace", "http://apisentinel.com/ws/employees");
    }

    public static String adminEmail() {
        return get("DEMO_ADMIN_EMAIL", "auth.admin.email", "admin@apisentinel.local");
    }

    public static String adminPassword() {
        return get("DEMO_ADMIN_PASSWORD", "auth.admin.password", "Admin@12345");
    }

    public static String userEmail() {
        return get("DEMO_USER_EMAIL", "auth.user.email", "user@apisentinel.local");
    }

    public static String userPassword() {
        return get("DEMO_USER_PASSWORD", "auth.user.password", "User@12345");
    }

    public static long responseTimeThresholdMs() {
        return Long.parseLong(get("RESPONSE_TIME_THRESHOLD_MS", "response.time.threshold.ms", "2500"));
    }

    public static boolean dbEnabled() {
        return Boolean.parseBoolean(get("DB_ENABLED", "db.enabled", "true"));
    }

    public static String dbUrl() {
        return get("DB_URL", "db.url", "jdbc:mysql://localhost:3306/api_sentinel?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String dbUsername() {
        return get("DB_USERNAME", "db.username", "sentinel_user");
    }

    public static String dbPassword() {
        return get("DB_PASSWORD", "db.password", "SentinelPass@2026");
    }

    private static String getExplicit(String envOrSysKey) {
        String sys = System.getProperty(envOrSysKey);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        String env = System.getenv(envOrSysKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return null;
    }

    private static String get(String envOrSysKey, String propKey, String defaultValue) {
        String explicit = getExplicit(envOrSysKey);
        if (explicit != null) {
            return explicit;
        }
        String prop = PROPS.getProperty(propKey);
        return (prop != null && !prop.isBlank()) ? prop.trim() : defaultValue;
    }
}
