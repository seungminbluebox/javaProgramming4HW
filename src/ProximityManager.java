import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class ProximityManager implements ILocationObserver, IProximitySubject {
    private List<POI> all;
    private int topK;
    private double proximityMeters;
    private List<IProximityObserver> observers;
    private Set<String> nearestNames;
    private List<String> nearestOrder;
    private Set<String> inside;

    public ProximityManager(List<POI> all, int topK, double proximityMeters) {
        this.all = Objects.requireNonNull(all);
        this.topK = Math.max(1, topK);
        this.proximityMeters = Math.max(0.0, proximityMeters);
        this.observers = new ArrayList<>();
        this.nearestOrder = new ArrayList<>();
        this.inside = new HashSet<>();
        this.nearestNames = new HashSet<>();

    }

    @Override
    public void addObserver(IProximityObserver o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(IProximityObserver o) {
        observers.remove(o);
    }

    // ProximityManager.java 내부에 추가
    @Override
    public void onLocationChanged(Location here) {
        // --- 1. 현재 위치 기준으로 모든 POI를 거리순으로 정렬 ---
        List<POI> sortedPois = new ArrayList<>(all); // all 리스트 : [A,B,C,D] here 현재위치
        sortedPois.sort(Comparator.comparingDouble(poi -> GeoUtil.distanceMeters(poi.location, here)));
        // sortedPois [ A{ name: "경복궁 향원정", location: Location(...) }, B, C, D ]

        // --- 2. Top-K 목록 변경 감지 ---
        // 정렬된 리스트에서 상위 K개만 잘라내기
        List<POI> topKPois = sortedPois.subList(0, Math.min(topK, sortedPois.size()));
        // topKPois [ A{ name: "경복궁 향원정", location: Location(...), B]

        // 잘라낸 리스트에서 이름만 뽑아서 새로운 순서 목록 생성
        List<String> newNearestOrder = topKPois.stream().map(poi -> poi.name).collect(Collectors.toList());
        // newNearestOrder: ["경복궁 향원정", "경복궁 근정전"]

        // 이전 Top-K 목록과 현재 목록이 다른지 비교
        if (!newNearestOrder.equals(this.nearestOrder)) { // nearestOrder []
            // 다르다면, Observer들에게 새로운 Top-K 목록 알림
            for (IProximityObserver observer : observers) {
                observer.onNearestChanged(topKPois);
                // topKPois [ A{ name: "경복궁 향원정", location: Location(...), B]
            }
            this.nearestOrder = newNearestOrder; // 현재 목록을 이전 목록으로 저장
            // nearestOrder [] => ["경복궁 향원정", "경복궁 근정전"]
        }

        // --- 3. 진입(Enter) / 이탈(Exit) 감지 ---
        Set<String> currentInside = new HashSet<>();
        for (POI poi : sortedPois) {
            // sortedPois [ A{ name: "경복궁 향원정", location: Location(...) }, B, C, D ]
            double distance = GeoUtil.distanceMeters(poi.location, here);
            if (distance <= proximityMeters) { // 반경 안에 들어왔다면
                currentInside.add(poi.name); // currentInside 셋에 추가
            }
            // currentInside { "경복궁 향원정", "경복궁 근정전" }
        }

        // 3-1. Enter 감지: (이전 inside에는 없는데) && (현재 currentInside에는 있음)
        for (String name : currentInside) {// currentInside { "경복궁 향원정", "경복궁 근정전" }
            if (!this.inside.contains(name)) { // this.inside = {}
                POI enteredPoi = findPoiByName(name); // 이름으로 POI 객체 찾기
                double distance = GeoUtil.distanceMeters(enteredPoi.location, here);
                for (IProximityObserver observer : observers) {
                    observer.onEnter(enteredPoi, distance);
                    // enteredPoi POI {name: "경복궁 향원정", location:{...}} distance 47.2
                }
            }
        }

        // 3-2. Exit 감지: (이전 inside에는 있었는데) && (현재 currentInside에는 없음)
        for (String name : this.inside) {
            if (!currentInside.contains(name)) {
                POI exitedPoi = findPoiByName(name); // 이름으로 POI 객체 찾기
                double distance = GeoUtil.distanceMeters(exitedPoi.location, here);
                for (IProximityObserver observer : observers) {
                    observer.onExit(exitedPoi, distance);
                }
            }
        }

        // --- 4. 현재 상태를 다음 비교를 위해 저장 ---
        this.inside = currentInside;
    }

    // 이름으로 POI 객체를 찾기 위한 도우미 메소드 (클래스 내부에 추가)
    private POI findPoiByName(String name) {
        for (POI poi : all) {
            if (poi.name.equals(name)) {
                return poi;
            }
        }
        return null;
    }
}