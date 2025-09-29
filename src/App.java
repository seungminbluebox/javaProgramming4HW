import java.util.List;

public class App {
    public static void main(String[] args) throws Exception {

        List<POI> pois = POIGsonFileLoader.load("POI.json");
        // Subject
        LocationManager lm = new LocationManager(5.0, 500);
        // Subject&Observer
        ProximityManager pm = new ProximityManager(pois, 2, 100.0);
        // Observer
        POIDetailView ui = new POIDetailView();
        ProximityLogger log = new ProximityLogger();
        lm.addObserver(pm);
        pm.addObserver(ui);
        pm.addObserver(log);
        // when location update..
        Location[] path = new Location[] {
                new Location(37.5779, 126.9760),
                new Location(37.5784, 126.9766),
                new Location(37.5789, 126.9772),
                new Location(37.5795, 126.9787),
                new Location(37.5797, 126.9794),
                new Location(37.5800, 126.9800)
        };
        for (Location g : path) {
            lm.updateLocation(g);
            Thread.sleep(600);
        }
    }
}