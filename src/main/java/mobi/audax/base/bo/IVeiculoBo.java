/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import mobi.audax.base.bean.Veiculo;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.exception.EntityNotFoundException;

/**
 *
 * @author links
 */
public interface IVeiculoBo extends IOperations<Veiculo> {

    Veiculo update(Long id, Veiculo veiculo) throws EntityNotFoundException;

}
