/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.type;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import mobi.audax.base.coordenada.Coordenada;
import org.locationtech.jts.geom.Point;

/**
 *
 * @author links
 */
@Converter
public class PointArrayTypeConverter implements AttributeConverter<Point[], String> {

    @Override
    public String convertToDatabaseColumn(Point[] x) {
        var builder = new StringBuilder();
        for (var p : x) {
            if (builder.length() > 0) {
                builder.append(",");
            }
            builder.append(Coordenada.pointToStr(p));
        }
        return "{" + builder + "}";
    }

    @Override
    public Point[] convertToEntityAttribute(String y) {
        return Coordenada.strToPointArray(y);
    }

}
