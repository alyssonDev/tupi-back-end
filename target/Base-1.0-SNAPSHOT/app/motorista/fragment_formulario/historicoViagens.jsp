<%@taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">

    <div class="card-body">
        <s:form acceptcharset="UTF-8" theme="bootstrap"
                cssClass="form-vertical" method="post" action="persistMotorista">

            <div class="row">
                <div class="col-4">
                    <label>Rotas</label>
                </div>
                <div class="col-1">
                    <label>Paradas</label>
                </div>
                <div class="col-1">
                    <label>Km</label>
                </div>
                <div class="col-2">
                    <label>Total da viagem</label>
                </div>
                <div class="col-2">
                    <label>Data da viagem</label>
                </div>
                <div class="col-2">
                    <label>Mapa</label>
                </div>
            </div>

            <div class="row">

                <div id="historicos"></div>

            </div>

            <div class="card-body">
                <div>
                    <nav>
                        <ul class="pagination justify-content-end" id="paginationHistory">
                        </ul>
                    </nav>
                </div>
            </div>


        </s:form>




    </div>



</compress:html>