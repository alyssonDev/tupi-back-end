/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import java.util.Calendar;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Usuario;
import mobi.audax.base.bo.IUsuarioBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IUsuarioDao;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.SenhaException;

/**
 *
 * @author links
 */
@Service
public class UsuarioBo extends AbstractService<Usuario> implements IUsuarioBo {

    @Autowired
    private IUsuarioDao dao;

    @Override
    protected IOperations<Usuario> getDao() {
        return dao;
    }

    @Override
    public Usuario persistOrThrow(Usuario usuario) throws Exception {
        var keepOldPwd = false;
        if (usuario == null) {
            throw new EntityNotFoundException(Usuario.class.getSimpleName());
        }
        // boolean matched = BCrypt.checkpw(entity.getSenha(), usuario.getSenha());
        if (usuario.getId() != null) {
            var entity = dao.load(usuario.getId());
            if (StringUtils.isBlank(usuario.getSenha())) {
                usuario.setSenha(entity.getSenha());
                keepOldPwd = true;
            }
        } else {
            if (dao.byEmail(usuario.getEmail()) != null) {
                throw new DuplicateConstraintViolationException(
                        "O login/e-mail informado já está associado GenerateSwagger outro usuário.");
            }
        }
        if (!keepOldPwd) {
            usuario.setSenha(BCrypt.hashpw(usuario.getSenha(), BCrypt.gensalt()));
        }
        return super.persist(usuario);
    }

    @Override
    public Usuario login(String email, String senha) throws LoginException, SenhaException {
        var usuario = dao.byEmail(email);
        if (usuario == null) {
            throw new LoginException();
        }
        if (!BCrypt.checkpw(senha, usuario.getSenha())) {
            throw new SenhaException();
        }
        usuario.setUltimoAcesso(Calendar.getInstance().getTime());
        usuario.setHash(DigestUtils.md5Hex(String.valueOf(Calendar.getInstance().getTimeInMillis())));
        return dao.persist(usuario);

    }

    @Override
    public Usuario byHash(String hash) {
        return dao.byHash(hash);
    }

    @Override
    public Usuario byEmail(String email) throws Exception {
        if (email == null) {
            throw new Exception();
        }
        return dao.byEmail(email);
    }

}
