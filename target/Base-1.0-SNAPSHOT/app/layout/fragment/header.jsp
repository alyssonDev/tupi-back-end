
<%
    HttpSession sessao = request.getSession();
    if (sessao.getAttribute("logged") == null) {
        response.sendRedirect("../home/login.jsp");
        out.print("<script>window.location = '../home/login.jsp';</script>");
    }
%>
<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-br">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=yes">
        <meta http-equiv="Content-type" content="text/html;charset=UTF-8" />
        <meta name="author" content="Audax App" />
        <title>Tupi</title>
        <link rel="icon" type="image/png" sizes="16x16"  href="../layout/img/icon/favicon.svg" />

        <link rel="stylesheet" type="text/css" href="https://js.api.here.com/v3/3.1/mapsjs-ui.css" />

        <link rel="stylesheet" type="text/css" href="../layout/css/bootstrap.min.css" />
        <link rel="stylesheet" type="text/css" href="../layout/css/bootstrap-reset.css" />
        <link rel="stylesheet" type="text/css" href="../layout/assets/font-awesome/css/all.min.css" />
        <link rel="stylesheet" type="text/css" href="../layout/css/slidebars.css" />
        <link rel="stylesheet" type="text/css" href="../layout/css/style.min.css" />
        <link rel="stylesheet" type="text/css" href="../layout/css/style-responsive.css" />
        <link rel="stylesheet" type="text/css" href="../layout/assets/toastr-master/toastr.css" />
        <link rel="stylesheet" type="text/css" href="../layout/assets/gritter/css/jquery.gritter.css" />
        <link rel="stylesheet" type="text/css" href="../layout/assets/bootstrap-fileupload/bootstrap-fileupload.css" />
        <link rel="stylesheet" type="text/css" href="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/css/select2.min.css" />
        <link rel="stylesheet" type="text/css" href="../layout/css/style-form-index.css" />
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/fancybox/3.5.6/jquery.fancybox.css" integrity="sha512-qBo2P8u+5h6pWWuCpn28kbpE2v4PzfQHOdEV3h5hqY/xwo2jtKyX+zoXb+aBauxyvcZI4Zli8zr1ciAB7b5y1A==" crossorigin="anonymous" referrerpolicy="no-referrer" />

        <style type="text/css">
            @import url('https://fonts.googleapis.com/css2?family=Inter:wght@500&family=Roboto:wght@300&display=swap');
            .directions li span.arrow {
                display: inline-block;
                min-width: 28px;
                min-height: 28px;
                background-position: 0px;
                background-image:
                    url("https://heremaps.github.io/maps-api-for-javascript-examples/map-with-route-from-a-to-b/img/arrows.png");
                position: relative;
                top: 8px;
            }

            .directions li span.depart {
                background-position: -28px;
            }

            .directions li span.rightturn {
                background-position: -224px;
            }

            .directions li span.leftturn {
                background-position: -252px;
            }

            .directions li span.arrive {
                background-position: -1288px;
            }
            #sidebar {
                z-index: 1;
            }
            .btn-primary:hover, .btn-primary:focus, .btn-primary:active, .btn-primary.active, .open .dropdown-toggle.btn-primary, .btn-primary.disabled, .btn-primary[disabled], .btn-primary.disabled.active, .btn-primary.active[disabled] {
                background-color: #001360;
                border-color: #001360;
            }
        </style>

        ${param.styles}
    </head>
    <body>

        <section id="container">

            <aside>
                <div id="sidebar" class="nav-collapse ">
                    <s:include value="menu.jsp" />
                </div>
            </aside>
            <section id="main-content">
                <section class="wrapper site-min-height">