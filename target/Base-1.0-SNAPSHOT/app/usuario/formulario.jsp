<%@taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
        </s:param>
    </s:include>


    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Cadastr&aacute;veis</s:param>
    </s:include>

    <section class="card">

        <div class="card-body">
            <img src="../layout/img/return_icon.svg" class="img-return" onclick="window.location = 'listUsuario'">
        </div>


        <header class="card-header-user">Cadastrar Usu&aacute;rio </header>

        <div class="card-body">

            <s:form acceptcharset="UTF-8" theme="bootstrap" cssClass="form-vertical" method="post" action="persistUsuario">
                <s:hidden name="usuario.id" />
                <s:hidden name="usuario.ultimoAcesso" />
                <s:hidden name="usuario.hash" />

                <s:textfield label="Nome" name="usuario.nome" required="true" maxlength="100" />
                <div class="row">
                    <div class="col-lg-6">
                        <s:textfield label="Email" name="usuario.email" required="true"
                                     type="email" maxlength="100" />
                    </div>
                    <div class="col-lg-6">
                        <s:password label="Senha" name="usuario.senha" />
                    </div>
                </div>

                <div class="row">
                    <div class="col-lg-4">
                        <s:select label="Status" list="booleanConditionEnum" listKey="key" listValue="value" name="usuario.ativo" />
                    </div>
                </div>


                <div class="card-body text-right">
                    <button type="button" class="btn btn-outline-primary" onclick="js_cancel('listUsuario')">Cancelar</button>
                    <button type="submit" class="btn btn-primary">Cadastrar usu&aacute;rio</button>
                </div>

            </s:form>

        </div>
    </section>



    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript" src="../usuario/js/script.min.js"></script>
        </s:param>
    </s:include>
</compress:html>