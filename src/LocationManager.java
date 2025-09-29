import java.util.ArrayList;
import java.util.List;

public class LocationManager implements ILocationSubject {
    private List<ILocationObserver> observers;
    private Location last;
    private long lastTsMs;
    private double distanceThresholdMeters;
    private long minUpdateIntervalMs;

    public LocationManager(double distanceThresholdMeters, long minUpdateIntervalMs) {
        this.distanceThresholdMeters = distanceThresholdMeters;
        this.minUpdateIntervalMs = minUpdateIntervalMs;
        this.observers = new ArrayList<>();
        this.last = null;
        this.lastTsMs = 0;
    }

    public void addObserver(ILocationObserver o) {
        observers.add(o);
    }

    public void removeObserver(ILocationObserver o) {
        observers.remove(o);
    }

    public void updateLocation(Location cur) {
        long currentTsMs = System.currentTimeMillis();

        if (last == null) {
            last = cur;
            lastTsMs = currentTsMs;

            for (ILocationObserver o : observers) {
                o.onLocationChanged(cur);
            }
            return;
        }
        long timeDiff = currentTsMs - lastTsMs;
        double ditance = GeoUtil.distanceMeters(last, cur);
        if (timeDiff > minUpdateIntervalMs && ditance > distanceThresholdMeters) {
            for (ILocationObserver o : observers) {
                o.onLocationChanged(cur);
            }
            last = cur;
            lastTsMs = currentTsMs;
        }
    }
}
