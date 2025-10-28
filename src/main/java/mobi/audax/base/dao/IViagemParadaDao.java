/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import mobi.audax.base.bean.ViagemParada;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IViagemParadaDao extends IOperations<ViagemParada> {

	ViagemParada iniciarViagem(ViagemParada viagemParada);

	ViagemParada getPorViagem(Long id_viagem, Long id_parada);

	void passouNaParada(ViagemParada viagemParada);


}
