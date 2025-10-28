package mobi.audax.base.bo;

import java.util.List;
import java.util.Set;

import org.json.JSONArray;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.dto.viagem.PosicaoViagemDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.ParadaFaltanteException;

public interface IRotaBo extends IOperations<Rota> {

    Set<Rota> listTodas();

    List<RotaDto> gerarRotasDto(Set<Rota> listTodas);

    Set<Rota> listByMotorista(Long id);

    TempoParadaDto tempoAteParada(PosicaoViagemDto posicaoViagemDto) throws ParadaFaltanteException;

    RotaDto gerarRotaDto(Rota rota);

    void queroRota(int id_rota, int id_motorista) throws DuplicateConstraintViolationException;

    Motorista minhaRota(int id_rota, int id_motorista);

    boolean paradaNaViagem(Long id_viagem, Long id_parada);

    JSONArray getLocation(Long id);

}
