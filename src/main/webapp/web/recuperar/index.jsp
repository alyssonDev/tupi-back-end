<%-- 
    Document   : ra
    Created on : 21 de mai. de 2022, 16:07:22
    Author     : links
--%>
<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true" enabled="true">

    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
            <style type="text/css">
                html,
                body {
                    height: 100%;
                }

                body {
                    display: flex;
                    align-items: center;
                    padding-top: 40px;
                    padding-bottom: 40px;
                    background-color: #cdcaff;
                    text-align: center;
                }

                .form {
                    max-width: 500px;
                    padding: 15px;
                }

                .form input[type="number"] {
                    margin-bottom: 10px;
                    border-bottom-right-radius: 0;
                    border-bottom-left-radius: 0;
                }

                .mb-10 {
                    margin-bottom: 10px;
                }
            </style>
        </s:param> 
    </s:include>

    <main class="form w-300 m-auto">
        <form method="post" action="senhaUpdate">
            <input type="hidden" name="id" value="${user.id}" />
            <input type="hidden" name="class" value="${user.token}" />
            <img class="mb-4" src="../app/layout/img/icon/logo.svg" alt="" width="72" height="57" />
            <h1 class="h3 mb-3 fw-normal">Olá, ${user.nome}</h1>

            <div class="form-floating mb-10">
                <input type="password" name="senha" id="senha" class="form-control" id="floatingInput" required="true" minlength="6" />
                <label for="floatingInput">Informe nova senha</label>
            </div>

            <div class="form-floating mb-10">
                <input type="password" name="senhaReply" id="senhaReply" class="form-control" id="floatingInput" required="true" />
                <label for="floatingInput">Repita a senha</label>
            </div>

            <button class="w-100 btn btn-lg btn-primary" type="submit">
                Alterar Senha
            </button>
            <p class="mt-5 mb-3 text-muted" id="copyright">&copy;</p>
        </form>
    </main>


    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript">
                window.onload = function () {
                    document.getElementById("copyright").innerHTML = "&copy; " + (new Date().getFullYear());
                };
                
                let password = document.getElementById("senha");
                let confirm_password = document.getElementById("senhaReply");
                password.onchange = validatePassword;
                confirm_password.onkeyup = validatePassword;
                function validatePassword() {
                    if (password.value !== confirm_password.value) {
                        confirm_password.setCustomValidity("As senhas não são iguais");
                    } else {
                        confirm_password.setCustomValidity('');
                    }
                }

            </script>
        </s:param> 
    </s:include>
</compress:html>


