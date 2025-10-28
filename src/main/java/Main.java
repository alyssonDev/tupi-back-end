import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import mobi.audax.base.dto.QrCodeResponseDto;
import mobi.audax.base.util.DateDeserializer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 * @author links
 */
public class Main {

    public static void main(String[] args) throws IOException, InterruptedException, ParseException {

        String paidAt = "2020-11-21T23:30:24.352-03:00";

        System.out.println(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS-03:00").parse(paidAt));

    }

}
