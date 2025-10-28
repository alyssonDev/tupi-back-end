package mobi.audax.base.api.heres;

import java.util.List;

import mobi.audax.base.dto.rota.CoordenadaDto;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HeresMapsUtil {

    @NotNull
    @Contract(pure = true)
    public static String generateWayPoints(double latitude, double longitude, int wayPointNumber) {
        return "&waypoint" + wayPointNumber + "=geo!" + latitude + "," + longitude;
    }

    @Nullable
    public static String generateRequest(@NotNull List<CoordenadaDto> coords) {
        if (!coords.isEmpty()) {
            var request = new StringBuilder();
            for (var i = 0; i < coords.size(); i++) {
                request.append(
                        HeresMapsUtil.generateWayPoints(
                                coords.get(i).getLatitude(),
                                coords.get(i).getLongitude(),
                                i)
                );
            }
            return request.toString();
        }
        return null;
    }
}
