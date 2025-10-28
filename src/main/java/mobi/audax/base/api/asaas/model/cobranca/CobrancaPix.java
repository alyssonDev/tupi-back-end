package mobi.audax.base.api.asaas.model.cobranca;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.Getter;
import lombok.Setter;

@Configuration
@PropertySource("classpath:system.properties")
public class CobrancaPix {

	@Getter
//	@Value("${asaas.cobranca.pix.addressKey}")
	private String addressKey;
	@Getter
	@Setter
	private String description;
	@Getter
	@Setter
	private double value;
	@Getter
	@Setter
	private String expirationDate;
	
}
