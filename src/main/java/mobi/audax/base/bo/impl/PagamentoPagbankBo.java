package mobi.audax.base.bo.impl;

import com.google.gson.Gson;
import mobi.audax.base.api.asaas.service.PagbankService;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.bo.ICartaoBo;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.dto.pagbank.CobrancaPagbank;
import mobi.audax.base.dto.pagbank.CobrancaPixInput;
import mobi.audax.base.dto.pagbank.CobrancaPixPagbank;
import mobi.audax.base.exception.CriptoException;
import mobi.audax.base.util.EncryptorAesGcmPassword;
import mobi.audax.base.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletContext;

@Service
public class PagamentoPagbankBo {

	@Autowired
	private PagbankService service;

	@Autowired
    private EncryptorAesGcmPassword encryptorAesGcmPassword;

	@Autowired
	private ICartaoBo cartaoBo;

	@Autowired
	private SystemProperties systemProperties;

	/**
	 * Função responsável por realizar a cobrança do PIX
	 * @param input {@link CobrancaPagbank}
 	 * @return {@link CobrancaPagbank}
	 */
	public JSONObject cobrancaPix(CobrancaPixInput input) {
		var cobranca = CobrancaPixPagbank.convertInputOutput(input, systemProperties);

		var output = service.criarCobrancaPix(cobranca);
		LogUtil.out(String.valueOf(output), getClass());
        return output;
	}

	/**
	 * Função responsável por solicitar a cobrança de cartão de crédito ou débito.
	 * @param passageiroViagemDto {@link PassageiroViagemDto}
	 * @param passageiroViagem {@link PassageiroViagem}
	 * @param isCredit boolean
	 * @return {@link CobrancaPagbank}
	 * @throws {@link CriptoException}
	 */
	public JSONObject cobrancaCartao(ServletContext context, @NotNull PassageiroViagemDto passageiroViagemDto, PassageiroViagem passageiroViagem, boolean isCredit) throws CriptoException {
		LogUtil.out("cobrancaCartaoPagbank:", getClass());

		// region decode cartão do passageiro
		String numberPlain = "";
		var cartao = cartaoBo.load(passageiroViagemDto.getIdCartao());
		try {
			numberPlain = encryptorAesGcmPassword.decrypt(cartao.getCreditCardNumber());
		} catch (Exception e) {
			throw new CriptoException();
		}
		// endregion

		var encryptedCard = this.service.encryptCard(
				context,
				numberPlain,
				String.valueOf(cartao.getCvv()),
				StringUtils.leftPad(cartao.getMesExpiracao(), 2, "0"),
				"20" + cartao.getAnoExpiracao(),
				StringUtils.upperCase(cartao.getHolder())
		);


		if (encryptedCard != null) {
			var cobranca = CobrancaPagbank.convertPassageiroViagem(encryptedCard, passageiroViagemDto, passageiroViagem, systemProperties);

			var output = service.criarCobrancaCartao(cobranca, isCredit);
			LogUtil.out(String.valueOf(output), getClass());
			return output;
		} else {
			return null;
		}
	}

	/**
	 * Função responsável por criar uma solicitação de cartão de crédito ou débito
	 * @param referencia String id da cobrança
	 * @param valorEmCentavos Integer valor em centavos
	 * @return boolean
	 */
	public boolean estornar(String referencia, Integer valorEmCentavos) {
		return this.service.estornarCobranca(referencia, valorEmCentavos);
	}

}
