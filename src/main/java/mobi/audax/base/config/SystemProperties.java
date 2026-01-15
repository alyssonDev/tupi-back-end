package mobi.audax.base.config;


import lombok.AccessLevel;
import lombok.Getter;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Getter
@Configuration
@PropertySource("classpath:system.properties")
public class SystemProperties {

    @Value("${environment}")
    private String environment;

    @Value("${captcha.privatekey}")
    private String privateKey;
    @Value("${captcha.publickey}")
    private String publicKey;
    @Value("${server.socket}")
    private String socket;

    @Value("${asaas.cobranca.url}")
    private String cobrancaUrl;
    @Value("${asaas.cliente.url}")
    private String clienteUrl;
    @Value("${asaas.estorno.url}")
    private String estornoUrl;

    @Getter(AccessLevel.NONE)
    @Value("${asaas.token.dev}")
    private String asaasTokenDev;
    @Getter(AccessLevel.NONE)
    @Value("${asaas.token.pro}")
    private String asaasTokenPro;
    
    @Value("${crypt.pass}")
    private String encryptPass;

    @Value("${pagbank.cobranca.pix.url}")
    private String pagbankCobrancaPixUrl;

    @Value("${pagbank.public.key}")
    private String pagbankPublicKeyUrl;

    @Value("${pagbank.token}")
    private String pagbankToken;

    @Value("${pagbank.cobranca.cartao.credit.url}")
    private String pagbankCobrancaCartaoCreditUrl;

    @Value("${pagbank.cobranca.cartao.debit.url}")
    private String pagbankCobrancaCartaoDebitUrl;

    @Value("${pagbank.cobranca.cancelar.url}")
    private String pagbankCobrancaCancelarUrl;

    @Value("${payment.notification.url}")
    private String paymentNotificationUrl;

    @Value("${pagbank.encrypt.card}")
    private String pagbankEncryptCardUrl;

    @Value("${pagbank.encrypt.card.store}")
    private String pagbankEncryptCardStore;

    @Value("${pagbank.encrypt.card.path}")
    private String pagbankEncryptCardPath;

    @Value("${chrome.driver}")
    private String chromeDriver;

    public String getAsaasToken() {
        if (isDebugMode()) {
            return asaasTokenDev;
        } else {
            return asaasTokenPro;
        }
    }

    /**
     * Função verifica a properties para saber se o ambiente está flag em environment = dev
     * @return boolean
     */
    public boolean isDebugMode() {
        return this.environment.equalsIgnoreCase("dev");
    }

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }


}
