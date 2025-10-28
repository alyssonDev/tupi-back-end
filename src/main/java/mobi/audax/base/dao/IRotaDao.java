/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;
import java.util.Set;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Parada;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IRotaDao extends IOperations<Rota> {

    Set<Rota> listTodas();

    Set<Rota> listByMotorista(Long id);

    Rota inserirOrUpdate(Rota entity);

    void queroRota(int id_rota, int id_motorista);

    Motorista minhaRota(int id_rota, int id_motorista);

    boolean paradaNaViagem(Long id_viagem, Long id_parada);

    List<Parada> getLocation(Long id);

}
