
public interface ILocationSubject {
    void addObserver(ILocationObserver o);

    void removeObserver(ILocationObserver o);

    void updateLocation(Location latLon);

}