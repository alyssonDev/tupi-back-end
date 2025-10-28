<%@page import="java.util.Properties"%>
<%@taglib prefix="s" uri="/struts-tags"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress"%>
<compress:html>
    <!DOCTYPE html>
    <html lang="pt-br">
        <head>
            <meta charset="UTF-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0" />
            <link rel="stylesheet" type="text/css" href="../layout/css/style.css" />
            <!-- Bootstrap core CSS -->
            <link rel="stylesheet" type="text/css" href="../layout/css/bootstrap.min.css" />
            <link rel="stylesheet" type="text/css" href="../layout/css/bootstrap-reset.css" />

            <link rel="icon" type="image/png" sizes="16x16" href="../layout/img/icon/favicon.svg" />
            <link rel="stylesheet" type="text/css" href="../layout/assets/font-awesome/css/all.min.css" />
            <link rel="stylesheet" type="text/css" href="../layout/css/style-login.min.css" />
            <link rel="preconnect" href="https://fonts.gstatic.com" />
            <link href="https://fonts.googleapis.com/css2?family=Rubik:wght@400;600;700&display=swap" rel="stylesheet" />
            <meta name="theme-color" content="#373435" />
            <title>Login | Tupi</title>
            <script src="https://www.google.com/recaptcha/api.js" async defer></script>
        </head>
        <body class="login-body">
            <div class="container">

                <s:actionerror theme="bootstrap" />
                <s:actionmessage theme="bootstrap" />
                <s:fielderror theme="bootstrap" />


                <s:form id="form" acceptcharset="UTF-8" method="post" action="login" theme="bootstrap" cssClass="form-signin cmxform">
                    <s:token />
                    <div class="login-wrap">
                        <center>
                            <img style="padding-top: 40px; padding-bottom: 60px;" src="../layout/img/icon/logo.svg" />
                        </center>
                        <s:textfield label="Login" name="usuario.email" type="email" required="true" />
                        <s:password label="Senha" name="usuario.senha" required="true" />

                        <%
                            HttpSession sessao = request.getSession();
                            if (sessao.getAttribute("tentativa") != null && ((Integer) sessao.getAttribute("tentativa") >= 3)) {
                                Properties properties = new Properties();
                                properties.load(this.getClass().getClassLoader().getResourceAsStream("system.properties"));

                                out.print("<div class=\"g-recaptcha\" data-sitekey=\"" + properties.getProperty("captcha.publickey") + "\"></div>");
                            }
                        %>

                        <s:submit value="Entrar"/>
                    </div>
                </s:form>
            </div>

            <script type="text/javascript" src="../layout/js/jquery.js"></script>
            <script type="text/javascript">
                setTimeout(function () {
                    $(".alert").fadeOut(400);
                }, 3000);
            </script>

        </body>
    </html>
</compress:html>