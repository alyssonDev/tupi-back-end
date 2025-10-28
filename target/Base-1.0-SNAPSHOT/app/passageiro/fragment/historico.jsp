<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">

    <section>
        <div class="row" id="mini-title">
            <div class="col-1">
                <label>N°</label>
            </div>
            <div class="col-3 text-center">
                <label>Motorista</label>
            </div>
            <div class="col-2 text-center">
                <label>KM</label>
            </div>
            <div class="col-2 text-center">
                <label>Valor da viagem</label>
            </div>
            <div class="col-2 text-center">
                <label>Data da viagem</label>
            </div>
            <div class="col-2 text-center">
                <label>Mapa</label>
            </div>
        </div>
        <div class="row">
            <div id="historicos" ></div>
        </div>

        <div class="card-body">
            <div>
                <nav>
                    <ul class="pagination justify-content-end" id="paginationHistory">
                    </ul>
                </nav>
            </div>
        </div>


    </section>




</compress:html>