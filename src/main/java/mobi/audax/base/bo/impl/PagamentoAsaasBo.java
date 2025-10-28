package mobi.audax.base.bo.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.api.asaas.model.cobranca.Cobranca;
import mobi.audax.base.api.asaas.model.cobranca.CreditCard;
import mobi.audax.base.api.asaas.model.cobranca.CreditCardHolderInfo;
import mobi.audax.base.api.asaas.model.costumer.Costumers;
import mobi.audax.base.api.asaas.service.Cliente;
import mobi.audax.base.api.asaas.service.Cobraca;
import mobi.audax.base.api.asaas.service.Extorno;
import mobi.audax.base.api.firebase.FCM;
import mobi.audax.base.bean.Cartao;
import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bo.ICartaoBo;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.bo.IPassageiroViagemBo;
import mobi.audax.base.bo.IPassagemBo;
import mobi.audax.base.bo.IPrecoBaseBo;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.CartaoDto;
import mobi.audax.base.dto.EstornoAsaasDto;
import mobi.audax.base.exception.PaymentRefusedException;
import mobi.audax.base.util.EncryptorAesGcmPassword;

@Service
public class PagamentoAsaasBo {

    private static final double VLR_EXTORNO_NOVO_CARTAO = 1.00;
	@Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IPrecoBaseBo precoBaseBo;
    @Autowired
    private IPassageiroViagemBo passageiroViagemBo;
    @Autowired
    private IPassagemBo passagemBo;
    @Autowired
    private ICartaoBo cartaoBo;
    
    @Autowired
    private SystemProperties systemProperties;
    
    @Autowired
    private EncryptorAesGcmPassword encryptorAesGcmPassword;

    public void criarCostumers(Passageiro passageiro) {
        try {
            if (!systemProperties.isDebugMode()) {
                var js = new Cliente(systemProperties).novo(passagerioToCostumers(passageiro));
                passageiro.setIdCustomer(js.getString("id"));
                passageiroBo.persist(passageiro);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @NotNull
    private Cobranca cobranca(PassageiroViagem passageiroViagem, double valor) {
        var c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE, +1);

        var cobranca = new Cobranca();
        cobranca.setCustomer(passageiroViagem.getPassageiro().getIdCustomer());
        cobranca.setDueDate(new SimpleDateFormat("yyyy-MM-dd").format(c.getTime()));
        cobranca.setValue(valor);
        cobranca.setDescription("Viagem realizada com o Tupi");
        cobranca.setExternalReference(String.valueOf(passageiroViagem.getId()));
                
        List<Cartao> cartoes = passageiroViagem.getPassageiro().getCartoes();
        if(cartoes!=null) {
        	cartoes.forEach(cartao -> {
        		if(cartao.getDefaultPayment()) {        
        			
        			cobranca.setCreditCardToken(cartaoBo.FindCreditCardTokenById(cartao.getId()));
        			cobranca.setBillingType(cartao.getTipoCartao().name());
        		}
        	});	
        }
        
        return cobranca;
    }
    
    private Cobranca mountCobrancaNovoCartao(Passageiro passageiro, CartaoDto cartao) {
    	
        var c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE, +1);

        var cobranca = new Cobranca();
        cobranca.setCustomer(passageiro.getIdCustomer());
        cobranca.setDueDate(new SimpleDateFormat("yyyy-MM-dd").format(c.getTime()));
        cobranca.setValue(VLR_EXTORNO_NOVO_CARTAO);
        cobranca.setDescription("Validação de cartão realizada no Tupi");
        cobranca.setExternalReference(String.valueOf("newCardPassageiro"+passageiro.getIdCustomer()));
       
		cobranca.setCreditCard(passagerioCartaoToCreditCard(cartao));
        cobranca.setCreditCardHolderInfo(passagerioCartaoInfoToCreditCardHolderInfo(passageiro, cartao));
		
        
        return cobranca;
    }
    
    

    public void criarCobrancaCartao(PassageiroViagem passageiroViagem, double valor) throws PaymentRefusedException {
        try {

            JSONObject js;
            if (systemProperties.isDebugMode()) {
                System.out.println("override asaas payment");
                js = new JSONObject();
                js.put("status", "CONFIRMED");
                js.put("id", "test-dev");
                js.put("transactionReceiptUrl", "https://tupiondemand.com.br/");
            } else {
                js = new Cobraca(systemProperties).novo(this.cobranca(passageiroViagem, valor));
            }
            System.out.println(js.toString());

            var status = js.optString("status");
            if (status.equals("CONFIRMED") || status.equals("RECEIVED")) {
                var passagem = new Passagem();
                passagem.setIdCobranca(js.getString("id"));
                passagem.setValor(passageiroViagem.getValorPassagem());
                passagem.setDataPagamento(new Date());
                passagem.setComprovante(js.optString("transactionReceiptUrl"));
                
                List<Cartao> cartoes = passageiroViagem.getPassageiro().getCartoes();
                if(cartoes!=null) {
                	cartoes.forEach(cartao -> {
                		
                		if(cartao.getDefaultPayment()) {        
                			 cartao.setCreditCardToken(js.optString("creditCard.creditCardToken"));
                             cartao.setPassageiro(passageiroViagem.getPassageiro());
                             cartaoBo.persist(cartao);                			
                		}
                	});	
                }
               
                
                passageiroViagem.setPassagem(passagemBo.persist(passagem));
                passageiroViagemBo.guardarPassagem(passageiroViagem);
            } else {
                throw new PaymentRefusedException();
            }
        } catch (IOException | InterruptedException | PaymentRefusedException e) {
            throw new PaymentRefusedException();
        }
    }
    
    public Cartao validarNovoCartao(Passageiro passageiro, CartaoDto cartaoDto) throws PaymentRefusedException {
    	
    	//integrar com API de pagamento
    	
    	try {
    	//if(pagamento confirmado)
    		
    		System.out.println("persistendo novo cartão:");
    		System.out.println(cartaoDto);
    		System.out.println("CVV:");
    		System.out.println(Integer.valueOf( cartaoDto.getCvv()));
    		System.out.println("------------");
    		
	    	Cartao cartao = new Cartao();
	    	cartao.setMesExpiracao(cartaoDto.getMesExpiracao());
	    	cartao.setAnoExpiracao(Integer.valueOf( cartaoDto.getAnoExpiracao()));
	    	cartao.setCreditCardBrand(cartaoDto.getCreditCardBrand());
			cartao.setCreditCardNumber(encryptorAesGcmPassword.encrypt(cartaoDto.getNumero().getBytes(StandardCharsets.UTF_8)));
			cartao.setCvv(Integer.valueOf( cartaoDto.getCvv()));
			cartao.setHolder(cartaoDto.getHolder());
	    	cartao.setDefaultPayment(cartaoDto.getDefaultPayment());
	    	cartao.setTipoCartao(cartaoDto.getTipoCartao());
	    	cartao.setPassageiro(passageiro);
	    	
	    	System.out.println(cartao.getCreditCardNumber());
	    	
	    	return cartaoBo.persist(cartao);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    	
    	return null;
    	
//        try {
//
//            JSONObject js;
//            if (systemProperties.isDebugMode()) {
//                System.out.println("override asaas payment");
//                js = new JSONObject();
//                js.put("status", "CONFIRMED");
//                js.put("id", "test-dev");
//                js.put("transactionReceiptUrl", "https://tupiondemand.com.br/");
//            } else {
//                js = new Cobraca(systemProperties).novo(mountCobrancaNovoCartao(passageiro, cartaoDto));
//            }
//            System.out.println(js.toString());
//
//            var status = js.optString("status");
//            if (status.equals("CONFIRMED") || status.equals("RECEIVED")) {
//                               
//                Cartao cartao = new Cartao();
//                cartao.setCreditCardToken(js.optString("creditCard.creditCardToken"));
//                cartao.setPassageiro(passageiro);
//                cartaoBo.persist(cartao);
//                
//                String idCobranca = js.getString("id");
//                if(!systemProperties.isDebugMode()) {
//                	realizarEstornoNovoCartao(idCobranca);
//                }
//            } else {
//                throw new PaymentRefusedException();
//            }
//        } catch (IOException | InterruptedException | PaymentRefusedException e) {
//            throw new PaymentRefusedException();
//        }
    	
    }

    // {"errors":[{"code":"invalid_object","description":"Só é possível realizar o estorno parcial de cobranças recebidas via Pix."}]}
    public void realizarEstorno(PassageiroViagem passageiroViagem) {
        try {
            var precoBase = this.precoBaseBo.getLast();
            var taxa = precoBase.getTaxaCancelamento();
            var passagem = passageiroViagem.getPassagem();

            var delay = 1000 * 60 * precoBase.getMinutosCancelamento();
            var elapsed = Calendar.getInstance().getTimeInMillis() - passagem.getDataPagamento().getTime();
            if (elapsed < delay) {
                taxa = 0;
            }
            taxa = 0; // Só é possível realizar o estorno parcial de cobranças recebidas via Pix.
            var due = passageiroViagem.getValorPassagem() - taxa;

            var cobranca = this.cobranca(passageiroViagem, due);
            var estorno = new Extorno(systemProperties).realizarExtornoV2(cobranca, passageiroViagem.getPassagem().getIdCobranca());

            // salvando os dados do estorno
            passagem.setComprovanteEstorno(estorno.getComprovante());
            passagem.setEstorno(estorno.getValor());
            passagem.setDataEstorno(new Date());
            passagemBo.persist(passagem);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public EstornoAsaasDto realizarEstornoNovoCartao(String idCobranca) {
    	Cobranca cobranca = new Cobranca();
    	cobranca.setValue(VLR_EXTORNO_NOVO_CARTAO);
    	 try {
			return new Extorno(systemProperties).realizarExtornoV2(cobranca, idCobranca);
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
    	 return null;
    }


    public Costumers passagerioToCostumers(@NotNull Passageiro passageiro) {
        var costumers = new Costumers();
        costumers.setName(passageiro.getPessoa().getNome());
        costumers.setEmail(passageiro.getEmail());
        costumers.setPhone(passageiro.getPessoa().getCelular());
        costumers.setMobilePhone(passageiro.getPessoa().getCelular());
        costumers.setCpfCnpj(passageiro.getPessoa().getCpfFormat());
        costumers.setPostalCode("");
        costumers.setAddress("");
        costumers.setAddressNumber("");
        costumers.setComplement("");
        costumers.setProvince("");
        costumers.setExternalReference("");
        costumers.setNotificationDisabled(false);
        costumers.setAdditionalEmails("");
        costumers.setMunicipalInscription("");
        costumers.setStateInscription("");
        costumers.setObservations("");
        return costumers;
    }
    
    public CreditCard passagerioCartaoToCreditCard(@NotNull CartaoDto cartao) {
        var card = new CreditCard();
        card.setHolderName(cartao.getHolder());
        card.setNumber(cartao.getNumero());
        card.setExpiryMonth(cartao.getMesExpiracao());
        card.setExpiryYear(cartao.getAnoExpiracao());
        card.setCcv(cartao.getCvv());
        return card;
    }

    public CreditCardHolderInfo passagerioCartaoInfoToCreditCardHolderInfo(@NotNull Passageiro passageiro, @NotNull CartaoDto cartao) {
        var cardHolderInfo = new CreditCardHolderInfo();
        cardHolderInfo.setName(cartao.getHolder());
        cardHolderInfo.setEmail(passageiro.getEmail());
        cardHolderInfo.setCpfCnpj(passageiro.getPessoa().getCpfFormat());
        cardHolderInfo.setPostalCode(passageiro.getPessoa().getCepFormat());
        cardHolderInfo.setAddressNumber("0");
        cardHolderInfo.setAddressComplement("");
        cardHolderInfo.setPhone(passageiro.getPessoa().getCelular());
        cardHolderInfo.setMobilePhone("");
        return cardHolderInfo;
    }

	public void criarCobrancaPix(double valor, String hash, String pushToken) throws InterruptedException{
		JSONObject js = new JSONObject();
//        if (systemProperties.isDebugMode()) {
//            System.out.println("override asaas payment");
//            js = new JSONObject();
//            js.put("status", "CONFIRMED");
//            js.put("id", "test-dev");
//            js.put("transactionReceiptUrl", "https://tupiondemand.com.br/");
//        } else {
        	
        	var passageiro = this.passageiroBo.byHash(hash);
        	if(passageiro!=null) {
	            try {
					js = new Cobraca(systemProperties).novo(this.mountCobrancaPix(passageiro, valor));
				} catch (IOException | InterruptedException e) {
					e.printStackTrace();
					throw new InterruptedException(e.getMessage());
				}
        	}
//        }
        System.out.println(js.toString());

        var status = js.optString("status");
        if (status.equals("CONFIRMED") || status.equals("RECEIVED")) {
            var passagem = new Passagem();
            passagem.setIdCobranca(js.getString("id"));
            passagem.setValor(valor);
            passagem.setDataPagamento(new Date());
            passagem.setComprovante(js.optString("transactionReceiptUrl"));
            
            String linkPagamento = js.getString("invoiceUrl");
            //enviar push
            var fcm = new FCM();
            fcm.addParam(FCM.TITLE, "Pagamento via PIX");
            fcm.addParam(FCM.BODY, "Segue link para pagamento da viajem: " + linkPagamento);
            fcm.addParam(FCM.ACTION, "VIAGEM_CANCELADA");
            var retorno = fcm.send(pushToken);
            
        }
	}



	private Cobranca mountCobrancaPix(Passageiro passageiro, double valor) {
		 var c = Calendar.getInstance();
	        c.setTime(new Date());
	        c.add(Calendar.DATE, +1);

	        var cobranca = new Cobranca();
	        cobranca.setCustomer(passageiro.getIdCustomer());
	        cobranca.setDueDate(new SimpleDateFormat("yyyy-MM-dd").format(c.getTime()));
	        cobranca.setValue(valor);
	        cobranca.setDescription("Cobrança via PIX no Tupi");
	        cobranca.setExternalReference(String.valueOf("cobrancaPix"+passageiro.getIdCustomer()));
	        cobranca.setBillingType("PIX");
	       
//			cobranca.setCreditCard(passagerioCartaoToCreditCard(cartao));
//	        cobranca.setCreditCardHolderInfo(passagerioCartaoInfoToCreditCardHolderInfo(passageiro, cartao));
			
	        
	        return cobranca;
	}
}