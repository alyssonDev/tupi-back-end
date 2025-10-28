/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import mobi.audax.base.api.asaas.service.Extorno;
import mobi.audax.base.api.firebase.FCM;
import mobi.audax.base.bean.PassageiroNaoCadastrado;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bo.*;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dao.IPassageiroViagemDao;
import mobi.audax.base.dto.*;
import mobi.audax.base.dto.pagbank.BillingStatus;
import mobi.audax.base.dto.pagbank.CobrancaPixInput;
import mobi.audax.base.dto.pagbank.CobrancaPagbank;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.dto.passageiro.HistoricoPassageiroDto;
import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;
import mobi.audax.base.enumeration.TipoPagamentoEnum;
import mobi.audax.base.exception.*;
import mobi.audax.base.util.DateDeserializer;
import mobi.audax.base.util.LogUtil;
import mobi.audax.base.util.Util;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class PassageiroViagemBo extends AbstractService<PassageiroViagem> implements IPassageiroViagemBo {

    @Autowired
    private IPassageiroViagemDao dao;
    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IRotaBo rotaBo;
    @Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IPassageiroNaoCadastradoBo passageiroNaoCadastradoBo;
    @Autowired
    private PagamentoPagbankBo pagbankBo;
    @Autowired
    private IViagemParadaBo viagemParadaBo;
    @Autowired
    private IPassagemBo iPassagemBo;
    @Autowired
    private IPassageiroViagemBo iPassageiroViagemBo;
    @Autowired
    private IPrecoBaseBo iPrecoBaseBo;
    @Autowired
    private SystemProperties systemProperties;

    @Override
    protected IOperations<PassageiroViagem> getDao() {
        return dao;
    }

    @Override
    public List<HistoricoDto> loadByPassageiros(Long id) {
        return dao.loadByPassageiro(id);
    }

    @Override
    public JSONObject listPaginacaoHistorico(int limite, int paginacao, Long id) {
        var historico = dao.listPaginacaoHistorico(limite, paginacao, id);
        var js = new JSONObject();
        var entity = new JSONArray();
        for (var i = 0; i < historico.size(); i++) {
            var obj = new JSONObject();
            obj.put("id", i + 1 + limite * paginacao);
            obj.put("nomeMotorista", historico.get(i).getNome_motorista());
            obj.put("quantidadeViagens", historico.get(i).getDocCount());
            obj.put("valor", historico.get(i).getValor());
            obj.put("dataViagem", historico.get(i).getData() != null ? historico.get(i).getData().toString() : "");
            obj.put("idPassageiroViagem", historico.get(i).getId_viagem() == null ? "" : historico.get(i).getId_viagem().getId());
            entity.put(obj);
        }
        js.put("historico", entity);
        return js;
    }

    @Override
    public int quantidadeHistoricoTotal(Long id) {
        return dao.quantidadeHistoricoTotal(id);
    }

    @Override
    public PassageiroViagem inicarViagem(PassageiroViagem passageiroViagem) {
        return dao.inicarViagem(passageiroViagem);
    }

    @Override
    public List<HistoricoPassageiroDto> listHistoricoViagem(int limite, int pagina, int id_passageiro) {
        var historicos = dao.listHistoricoViagem(limite, pagina, id_passageiro);
        historicos.removeIf(h -> (h.getId_paradadesembarque() == null || h.getId_paradaembarque() == null));
        historicos.forEach(historico -> {
            try {
                historico.setRota(viagemBo.rotaPorViagemEntreParadas(historico.getId_viagem(), historico.getId_paradaembarque(), historico.getId_paradadesembarque()));
            } catch (RouteNotFoundException e) {
                System.out.println("Não pode montar o histórico por que a rota não está preparada");
            }
        });
        return historicos;
    }

    @Override
    public PassageiroViagem atualDoPassageiro(Long id_passageiro) {
        return dao.atualDoPassageiro(id_passageiro);
    }

    @Override
    public void passageiroParada(PassageiroViagem entity) {
        dao.passageiroParada(entity);
    }

    @Override
    public RotaDto rotaDoPassageiroNaViagem(Long id_passageiroviagem, Long id_passageiro)
            throws RouteNotFoundException {
        var passageiroViagem = paradasDoPassageiro(id_passageiro, id_passageiroviagem);
        return rotaBo.gerarRotaDto(
                viagemBo.carregarRotaPorViagemEntreParadas(passageiroViagem.getParadaEmbarque().getViagem().getId(),
                        passageiroViagem.getParadaEmbarque().getParada().getId(),
                        passageiroViagem.getParadaDesembarque().getParada().getId()));
    }

    private PassageiroViagem paradasDoPassageiro(Long id_passageiro, Long id_passageiroviagem) {
        return dao.paradasDoPassageiro(id_passageiro, id_passageiroviagem);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void cancelarAtual(int id_viagem, int id_passageiro) throws PassageiroSemViagemException, CancelamentoNaoAutorizadoException {
        var passageiroViagem = atualDoPassageiro((long) id_passageiro);
        if (passageiroViagem == null || passageiroViagem.getPassageiro() == null || passageiroViagem.getPassageiro().getId() == null) {
            throw new PassageiroSemViagemException();
        }
        var passagem = passageiroViagem.getPassagem();
        if (passagem.getDataPagamento() != null) { // se foi pago tem que verificar a questão do estorno
            var precoBase = iPrecoBaseBo.getLast();
            var taxa = precoBase.getTaxaCancelamento();

            var delay = 1000 * 60 * precoBase.getMinutosCancelamento();
            var elapsed = Calendar.getInstance().getTimeInMillis() - passagem.getDataPagamento().getTime();
            if (elapsed < delay) {
                taxa = 0;
            }
            var due = passageiroViagem.getValorPassagem() - taxa;
            if (systemProperties.isDebugMode()) {
                LogUtil.out("Valor da passagem: " + passageiroViagem.getValorPassagem(), getClass());
                LogUtil.out("Taxa de cancelamento: " + taxa, getClass());
                LogUtil.out("Valor do estorno: " + due, getClass());
            }

            var valor = (int) (due * 100.0); // converter para centavos
            if (valor > 0) { // estorna somente se o valor da taxa for maior que 0 centavos
                var estornado = pagbankBo.estornar(passagem.getIdCobranca(), valor);
                if (estornado) {
                    passagem.setComprovanteEstorno("Estorno realizado via API pagbank.");
                    passagem.setEstorno(due);
                    passagem.setDataEstorno(new Date());
                    iPassagemBo.persist(passagem);

                    dao.cancelarAtual(passageiroViagem);
                } else {
                    throw new CancelamentoNaoAutorizadoException();
                }
            } else { // caso o valor seja menor ou igual a zero centavos de estorno não é realizado e somente a solicitação da corrida acontece.
                dao.cancelarAtual(passageiroViagem);
            }
        } else { // se não foi pago apenas cancela a solicitção atual da corrida.
            dao.cancelarAtual(passageiroViagem);
        }
    }

    @Override
    public void finalizarViagem(int id_viagem, int id_passageiro, int id_paradadesembarque) throws PassageiroSemViagemException, PassageiroEmViagemException {
        var passageiroViagem = atualDoPassageiroEmbarcado((long) id_passageiro, (long) id_viagem);
        if (passageiroViagem == null || passageiroViagem.getPassageiro() == null || passageiroViagem.getPassageiro().getId() == null) {
            throw new PassageiroEmViagemException();
        }
        var vp = dao.idParadaDesembarqueByViagemParada((long) id_viagem, (long) id_paradadesembarque);
        dao.finalizarViagem(passageiroViagem, vp.getViagem().getId());
    }

    private PassageiroViagem atualDoPassageiroEmbarcado(Long valueOf, Long long1) {
        return dao.atualDoPassageiroEmbarcado(valueOf, long1);
    }

    @Override
    public void paraTerceiros(PassageiroViagem passageiroViagem) {
        dao.paraTerceiros(passageiroViagem);
    }

    /**
     * Função resposnável por atualizar os dados da passagem
     *
     * @param passageiroViagem {@link PassageiroViagem}
     * @param viagem           {@link PassageiroConfirmarViagemDto}
     */
    private void calcularGuardarPassagem(PassageiroViagem passageiroViagem, @NotNull PassageiroConfirmarViagemDto viagem) {
        var passageiros = viagem.getPassageiroNaoCadastrados() != null ? viagem.getPassageiroNaoCadastrados().size() : 0;
        if (viagem.isParaMim()) {
            passageiros++;
        }
        LogUtil.out("VALOR DISPLAY : " + viagem.getValorPassagem(), getClass());
        LogUtil.out("PASSAGEIROS : " + passageiros, getClass());

        var valorViagem = viagem.getValorPassagem() * passageiros;
        LogUtil.out("VALOR VIAGEM : " + valorViagem, getClass());
        passageiroViagem.setValorPassagem(valorViagem);

        dao.atualizarValorPassagem(passageiroViagem);
    }

    @Override
    public void guardarPassagem(PassageiroViagem passageiroViagem) {
        dao.guardarPassagem(passageiroViagem);
    }

    @Override
    public void confirmarPassageiros(@NotNull ParadaPassageiroViagemDto ppvd) throws EntityNotFoundException {
        var viagemParada = viagemParadaBo.getPorViagem(ppvd.getViagem(), ppvd.getParada());
        if (viagemParada == null) {
            throw new EntityNotFoundException("Passageiro ou Viagem");
        }
        if (viagemParada.getDateMomentoPassagem() == null) {
            viagemParada.setDateMomentoPassagem(new Date());
        }
        viagemParadaBo.passouNaParada(viagemParada);
        if (ppvd.getParadaPassageiroViagem() != null) {
            ppvd.getParadaPassageiroViagem().forEach(passageiro -> {
                var entity = this.atualDoPassageiro(passageiro.getPassageiro());
                if (entity != null) {
                    if (passageiro.isEmbarcou()) {
                        entity.setDateEmbarque(new Date());
                        entity.setEmbarcou(true);
                    } else {
                        entity.setDateEmbarque(null);
                        entity.setDesembarcou(false);
                    }
                    this.passageiroParada(entity);
                    viagemBo.enviarSubidaPassageiro(passageiro);
                }
            });
        }
    }

    @Transactional(rollbackOn = {Exception.class})
    @Override
    public RotaDto confirmarViagem(ServletContext context, @NotNull PassageiroConfirmarViagemDto confirmarViagemDto) throws PaymentRefusedException, EntityNotFoundException, RouteNotFoundException, CriptoException {
        // region criação de passageiro viagem
        var passageiroViagem = new PassageiroViagem();
        passageiroViagem.setParaMim(confirmarViagemDto.isParaMim());
        passageiroViagem.setParadaEmbarque(viagemParadaBo.getPorViagem(confirmarViagemDto.getViagem(), confirmarViagemDto.getParadaEmbarque()));
        passageiroViagem.setParadaDesembarque(viagemParadaBo.getPorViagem(confirmarViagemDto.getViagem(), confirmarViagemDto.getParadaDesembarque()));
        if (passageiroViagem.getParadaDesembarque() == null || passageiroViagem.getParadaEmbarque() == null) {
            throw new EntityNotFoundException("Rota");
        }
        var passageiro = passageiroBo.load(confirmarViagemDto.getPassageiro());
        if (passageiro == null) {
            throw new EntityNotFoundException("Passageiro");
        }
        passageiroViagem.setPassageiro(passageiro);
        passageiroViagem.setValorPassagem(confirmarViagemDto.getValorPassagem());
        passageiroViagem = this.inicarViagem(passageiroViagem);
        if (!confirmarViagemDto.isParaMim()) {
            passageiroViagem.setDateDesembarque(new Date());
            passageiroViagem.setDateEmbarque(new Date());
            passageiroViagem.setEmbarcou(true);
            passageiroViagem.setDesembarcou(true);
            this.paraTerceiros(passageiroViagem);
        }
        // endregion

        var rota = viagemBo.rotaPorViagem(confirmarViagemDto.getViagem());

        var passageiroViagemDto = new PassageiroViagemDto();
        passageiroViagemDto.setId(passageiro.getId());
        passageiroViagemDto.setNome(passageiro.getPessoa().getNome());
        passageiroViagemDto.setCpf(passageiro.getPessoa().getCpf());
        passageiroViagemDto.setParadaEmbarque(ParadaDto.builder().id(confirmarViagemDto.getParadaEmbarque()).build());
        passageiroViagemDto.setIdCartao(confirmarViagemDto.getIdCartao());

        // region atualiza o push do passageiro para o mais atualizado.
        if (StringUtils.isNotBlank(confirmarViagemDto.getPush())) {
            passageiro.setPushId(confirmarViagemDto.getPush());
            passageiroBo.persist(passageiro);
        }
        // endregion

        // region cadastra os passageiros não cadastrados no TUPI para exibir no momento do embarque.
        if (confirmarViagemDto.getPassageiroNaoCadastrados() != null) {
            for (var naoCadastrado : confirmarViagemDto.getPassageiroNaoCadastrados()) {
                var passageiroNaoCadastrado = new PassageiroNaoCadastrado();
                passageiroNaoCadastrado.setNome(naoCadastrado.getNome());
                passageiroNaoCadastrado.setDocumento(Util.toLong(naoCadastrado.getDocumento()));
                passageiroNaoCadastrado.setPassageiroViagem(passageiroViagem);
                passageiroNaoCadastradoBo.persist(passageiroNaoCadastrado);
            }
        }

        // endregion

        this.calcularGuardarPassagem(passageiroViagem, confirmarViagemDto);

        if (confirmarViagemDto.getTipoPagamento() == TipoPagamentoEnum.PIX) {
            var pgtoPix = CobrancaPixInput.builder()
                    .cpf(Util.zeroFill(passageiro.getPessoa().getCpf(), 11))
                    .nome(passageiro.getPessoa().getNome())
                    .valor(passageiroViagem.getValorPassagem())
                    .email(passageiro.getEmail())
                    .build();

            var output = pagbankBo.cobrancaPix(pgtoPix);
            if (output != null && output.has("qr_codes") && !output.getJSONArray("qr_codes").isEmpty()) {
                var referenceId = output.getString("reference_id");
                this.salvarPassagem(referenceId, null, confirmarViagemDto.getTipoPagamento(), passageiroViagem);

                var jqrcode = output.getJSONArray("qr_codes").getJSONObject(0).toString();
                var gson = new GsonBuilder().registerTypeAdapter(Date.class, new DateDeserializer()).create();
                rota.setQrCodes(gson.fromJson(jqrcode, QrCodeResponseDto.class));
            } else {
                throw new PaymentRefusedException();
            }
        } else {
            var output = pagbankBo.cobrancaCartao(
                    context,
                    passageiroViagemDto,
                    passageiroViagem,
                    confirmarViagemDto.getTipoPagamento() == TipoPagamentoEnum.CREDITO
            );

            if (output != null && output.getString("status").equalsIgnoreCase("PAID")) {
                var referenceId = output.getString("reference_id");
                this.salvarPassagem(referenceId, new Date(), confirmarViagemDto.getTipoPagamento(), passageiroViagem);

                viagemBo.enviarPassageirosParaMotorista(viagemBo.motoristaDaViagem(confirmarViagemDto.getViagem()), passageiroViagemDto);
            } else {
                throw new PaymentRefusedException();
            }
        }

        return rota;
    }

    /**
     * Função responsável por salvar a passagem do passageiro.
     *
     * @param id               String id único que representa a passagem
     * @param dataPagamento    Date
     * @param tipoPagamento    {@link TipoPagamentoEnum}
     * @param passageiroViagem {@link PassageiroViagem}
     */
    private void salvarPassagem(String id, Date dataPagamento, TipoPagamentoEnum tipoPagamento, @NotNull PassageiroViagem passageiroViagem) {
        var passagem = new Passagem();
        passagem.setIdCobranca(id);
        passagem.setValor(passageiroViagem.getValorPassagem());
        passagem.setTipoPagamento(tipoPagamento);
        passagem.setDataPagamento(dataPagamento);
        passagem.setComprovante(null);
        passagem.setPago(tipoPagamento != TipoPagamentoEnum.PIX);
        passagem = iPassagemBo.persist(passagem);

        passageiroViagem.setPassagem(passagem);
        iPassageiroViagemBo.guardarPassagem(passageiroViagem);
    }

    @Override
    public List<ProximoParadaDto> proximoParada(Viagem viagem, double lat, double lng) {
        return dao.proximoParada(viagem, lat, lng);
    }

    @Override
    public void autoDesembarque(Viagem viagem) {
        var pushs = dao.autoDesembarque(viagem);
        if (pushs != null && !pushs.isEmpty()) {
            pushs.forEach(push -> {
                try {
                    var fcm = new FCM();
                    fcm.addParam(FCM.TITLE, "Obrigado por viajar com TUPI");
                    fcm.addParam(FCM.BODY, "");
                    fcm.addParam(FCM.ACTION, "CHEGOU");
                    var retorno = fcm.send(push.getPush());
                    System.out.println(retorno);
                } catch (Exception e) {
                    System.err.println("Erro na tentativa de envio de PUSH para avisar TUPI chegou");
                    e.printStackTrace();
                }
            });
        }
    }

    @Override
    public PassageiroViagem minhaViagemAtualPassageiro(long id) {
        var viagens = viagemBo.ativas();
        if (viagens == null || viagens.isEmpty()) {
            return null;
        } else {
            return dao.minhaViagemAtualPassageiro(id, viagens);
        }
    }

    @Override
    public PassageiroViagem byPassagem(Passagem passagem) {
        return dao.byPassagem(passagem);
    }
}
