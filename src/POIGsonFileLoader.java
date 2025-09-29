
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class POIGsonFileLoader {
    public static List<POI> load(String filePath) throws java.io.IOException {
        List<POI> result = new ArrayList<>();

        try (FileReader reader = new FileReader(filePath)) { // POI.json을 읽음
            // Parse the JSON file
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject(); // 전체 json 객체 {"pois": [...]}
            JsonArray poisArray = jsonObject.getAsJsonArray("pois"); // pois키 배열 [{"name": "경복궁 향원정", "location": {}},]
            // Iterate over pois array in JSON
            for (JsonElement element : poisArray) { // 배열 요소 순환

                JsonObject obj = element.getAsJsonObject(); // {"name": "경복궁 향원정", "location": {...}}
                // name
                String name = obj.get("name").getAsString(); // "경복궁 향원정"
                // location
                JsonObject locObj = obj.getAsJsonObject("location");// { "latitude": 37.3, "longitude": 126.2 }
                if (locObj == null) // location정보가 없으면 그냥 진행해
                    continue;

                Double lat = readDouble(locObj, "latitude", "lat"); // { "latitude": 37.3, "longitude": 126.2 } 에서
                Double lon = readDouble(locObj, "longitude", "lon");// latitude:우선적으로 찾을 이름 lat : 후순위 이름
                if (lat == null || lon == null) // 없으면 그냥 진행해
                    continue;

                result.add(new POI(name, new Location(lat, lon))); // POI("경복궁 향원정", Location(37.5806903, 126.9769632))
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result; // 다 순회하여 정제된 list를 반환함
    }

    // Allow a number or number string (if none, then null)
    private static Double readDouble(JsonObject o, String primary, String alternate) {
        JsonElement e = o.get(primary);
        if (e == null || e.isJsonNull())// primary키로 접근가능한지 확인
            e = o.get(alternate);
        if (e == null || e.isJsonNull())// primary, alt의 값이 잇는지 확인
            return null;
        // 해당 값이 있다면 lat:... lon:...
        if (e.isJsonPrimitive()) { // lat, lon의 값이 원시타입이라면(json의 관점으론 String도 원시타입)
            try {
                if (e.getAsJsonPrimitive().isNumber())
                    return e.getAsDouble(); // 숫자타입이라면 double타입으로 변환
                if (e.getAsJsonPrimitive().isString())
                    return Double.parseDouble(e.getAsString().trim()); // 문자열타입이라면 double타입으로 변환
            } catch (NumberFormatException ignore) {
            }
        }
        return null;
    }
}
