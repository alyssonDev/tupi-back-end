/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.dto.pagbank.CobrancaPagbank;
import mobi.audax.base.dto.pagbank.QrCodeDto;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author links
 */
@Getter
@Setter
public class RotaDto {

    private Long id;
    private CoordenadaDto partida;
    private CoordenadaDto destino;
    private List<ParadaDto> paradas;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private int distancia;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String inicio;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fim;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String nome;

    @JsonProperty("qr_codes")
    private QrCodeResponseDto qrCodes;

}
