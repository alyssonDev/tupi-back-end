package mobi.audax.base.coordenada;

import java.util.ArrayList;
import java.util.Arrays;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Point;

import mobi.audax.base.domainmodel.StringModify;
import mobi.audax.base.dto.rota.CoordenadaDto;
import org.apache.commons.lang3.StringUtils;

public class Coordenada {

    @Nullable
    public static Point strToPoint(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        value = StringModify.removeFristLastCaracter(value);
        var XY = value.split(",");
        var x = Double.valueOf(XY[0]);
        var y = Double.valueOf(XY[1]);

        return generatePointer(x, y);
    }

    @Nullable
    public static Point[] strToPointArray(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        var points = new ArrayList<Point>();
        var list = Arrays.asList(StringModify.removeFristLastCaracter(value).split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1));
        list.forEach(pt -> {
            var data = StringUtils.replaceEach(pt, new String[]{"(", ")", "\""}, new String[]{"", "", ""});
            var XY = data.split(",");
            var x = Double.valueOf(XY[0]);
            var y = Double.valueOf(XY[1]);

            points.add(generatePointer(x, y));
        });
        return points.toArray(Point[]::new);
    }

    @NotNull
    public static String pointToStr(@NotNull Point value) {
        return "(" + value.getCoordinate().x + "," + value.getCoordinate().y + ")";
    }

    @NotNull
    public static Point coordinateToPointer(String coordenada) {
        coordenada = StringModify.removeFristLastCaracter(coordenada);

        var XY = coordenada.split(",");
        var x = Double.valueOf(XY[0]);
        var y = Double.valueOf(XY[1]);

        return generatePointer(x, y);
    }

    @NotNull
    @Contract("_, _ -> new")
    public static Point generatePointer(double x, double y) {
        return new Point(new Coordinate(x, y), null, 0);
    }

    @NotNull
    public static String coordenadaDtoToString(CoordenadaDto coordenadaDto) {
        return "(" + coordenadaDto.getLatitude() + "," + coordenadaDto.getLongitude() + ")";
    }

    @NotNull
    @Contract(pure = true)
    public static String coordenadaToString(double x, double y) {
        return "(" + x + "," + y + ")";
    }

    @NotNull
    @Contract("null -> new")
    public static CoordenadaDto stringToCoordenadaDto(String coordenada) {
        if (coordenada == null) {
            return new CoordenadaDto();
        }
        var point = coordinateToPointer(coordenada);
        var coordenadaDto = new CoordenadaDto();
        coordenadaDto.setLatitude(point.getCoordinate().getX());
        coordenadaDto.setLongitude(point.getCoordinate().getY());
        return coordenadaDto;
    }

}
