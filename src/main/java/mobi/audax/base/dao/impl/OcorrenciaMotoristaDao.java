/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.OcorrenciaMotorista;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IOcorrenciaMotoristaDao;
import mobi.audax.base.database.table.Query;
import mobi.audax.base.database.table.TableName;

@Repository
public class OcorrenciaMotoristaDao extends AbstractHibernateDao<OcorrenciaMotorista> implements IOcorrenciaMotoristaDao {

    public OcorrenciaMotoristaDao() {
        super(OcorrenciaMotorista.class);
    }

    @Override
    public void persist(@NotNull Long id_ocorrencia, @NotNull Long id_motorista) {
        var valores = new ArrayList<String>();
        valores.add(id_ocorrencia.toString());
        valores.add(id_motorista.toString());

        var sql = Query.insert(OcorrenciaMotorista.class, Query.allFileds(OcorrenciaMotorista.class), String.join(",", valores));
        getCurrentSession().createNativeQuery(sql).executeUpdate();
    }

}