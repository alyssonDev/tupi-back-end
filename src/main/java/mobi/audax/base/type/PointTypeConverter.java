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
public class PointTypeConverter implements AttributeConverter<Point, String> {

    @Override
    public String convertToDatabaseColumn(Point x) {
        return Coordenada.pointToStr(x);
    }

    @Override
    public Point convertToEntityAttribute(String y) {
        return Coordenada.strToPoint(y);
    }

}
