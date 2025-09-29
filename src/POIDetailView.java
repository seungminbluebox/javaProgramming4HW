import java.util.List;

public class POIDetailView implements IProximityObserver {
    @Override
    public void onNearestChanged(List<POI> nearestSorted) {
        System.out.println("[UI] Top-K nearest updated:");
        // #1 경복궁 근정문 및 행각 @ (37.57814, 126.9767)
        for (int i = 0; i < nearestSorted.size(); i++) {
            System.out.printf("#%d %s %n", i + 1, nearestSorted.get(i));
        }
    }

    @Override
    public void onEnter(POI poi, double distanceMeters) {
        // [UI] ENTER range: 경복궁 근정문 및 행각 (67.2m)
        System.out.printf("[UI] ENTER range: %s (%.1fm)%n", poi.name, distanceMeters);
    }

    @Override
    public void onExit(POI poi, double distanceMeters) {
        System.out.printf("[UI] Exit range: %s (%.1fm)%n", poi.name, distanceMeters);

    }
}
