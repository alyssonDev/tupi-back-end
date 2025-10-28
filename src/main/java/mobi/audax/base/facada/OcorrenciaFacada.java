package mobi.audax.base.facada;

import java.util.Date;
import java.util.stream.Collectors;
import javax.transaction.Transactional;

import mobi.audax.base.api.firebase.FCM;
import mobi.audax.base.bo.*;
import mobi.audax.base.bo.impl.PagamentoAsaasBo;
import mobi.audax.base.dto.PassageiroViagemDto;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Ocorrencia;
import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.exception.NotFoundException;
import mobi.audax.base.restful.dto.OcorrenciaDto;
import mobi.audax.base.restful.motorista.dto.OcorrenciaMotoristaDto;
import mobi.audax.base.restful.passageiro.dto.OcorrenciaPassageiroDto;

@Service
public class OcorrenciaFacada {

    @Autowired
    private IOcorrenciaBo ocorrenciaBo;
    @Autowired
    private IMotoristaBo motoristaBo;
    @Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IOcorrenciaMotoristaBo ocorrenciaMotoristaBo;
    @Autowired
    private IOcorrenciaPassageiroBo ocorrenciaPassageiroBo;
    @Autowired
    private IPassageiroViagemBo iPassageiroViagemBo;
    @Autowired
    private PagamentoAsaasBo pagamentoAsaasBo;

    @Transactional(rollbackOn = Exception.class)
    public void ocorrenciaViaMotorista(OcorrenciaMotoristaDto ocorrenciaDto) throws NullPointerException, NotFoundException {
        var ocorrencia = registre(ocorrenciaDto);
        if (ocorrenciaDto.getMotorista() == null) {
            throw new NullPointerException();
        }
        var driver = motoristaBo.load(ocorrenciaDto.getMotorista());
        if (driver == null) {
            throw new NotFoundException(Motorista.class);
        }
        ocorrenciaMotoristaBo.persist(ocorrencia.getId(), driver.getId());
        viagemBo.forceFinalizarViagem(driver.getId());

        var passagers = this.viagemBo.passageiros(ocorrencia.getViagem().getId());
        passagers.forEach(entity -> {
            // region envia o push para os passageiros
            if (StringUtils.isNotBlank(entity.getPush())) {
                var fcm = new FCM();
                fcm.addParam(FCM.TITLE, "Sua viagem foi cancelada");
                fcm.addParam(FCM.BODY, "Ocorreu um problema com seu TUPI e sua viagem precisou ser cancelada, o valor pago foi estornado para sua conta. Motivo informado pelo motorista: " + ocorrenciaDto.getOcorrenciaEnum().getName());
                fcm.addParam(FCM.ACTION, "VIAGEM_CANCELADA");
                var retorno = fcm.send(entity.getPush());
                System.out.println(retorno);
            }
            // endregion
        });

        var entities = passagers.stream().filter(p -> !p.isEmbarcou()).collect(Collectors.toSet());
        entities.forEach(entity -> {
            // region realiza os estornos
            if (entity.getId() != null) {
                var pv = this.iPassageiroViagemBo.atualDoPassageiro(entity.getId());
                pagamentoAsaasBo.realizarEstorno(pv);
            }
            // endregion
        });
    }

    @Transactional(rollbackOn = Exception.class)
    public void ocorrenciaViaPassageiro(OcorrenciaPassageiroDto ocorrenciaDto) throws NullPointerException, NotFoundException {
        var ocorrencia = registre(ocorrenciaDto);
        if (ocorrenciaDto.getPassageiro() == null) {
            throw new NullPointerException();
        }
        var entity = passageiroBo.load(ocorrenciaDto.getPassageiro());
        if (entity == null) {
            throw new NotFoundException(Passageiro.class);
        }
        ocorrenciaPassageiroBo.persist(ocorrencia.getId(), entity.getId());
    }

    private Ocorrencia registre(@NotNull OcorrenciaDto ocorrenciaDto) throws NullPointerException {
        var entity = new Ocorrencia();
        entity.setOcorrenciaEnum(ocorrenciaDto.getOcorrenciaEnum());
        entity.setAcontecimento(ocorrenciaDto.getAcontecimento());
        entity.setAcontecidoAt(new Date());
        if (ocorrenciaDto.getViagem() == null) {
            throw new NullPointerException();
        }
        entity.setViagem(viagemBo.load(ocorrenciaDto.getViagem()));
        entity = ocorrenciaBo.persist(entity);
        return entity;

    }
}
