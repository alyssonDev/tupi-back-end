package mobi.audax.base.api.asaas.service.commons;

import mobi.audax.base.config.SystemProperties;

public abstract class AsaasConfiguration {

    protected final SystemProperties properties;

    public AsaasConfiguration(final SystemProperties systemProperties) {
        this.properties = systemProperties;
    }
}
