import java.time.LocalTime;
import java.util.List;

/**
 * ABSTRACTION (interface): anything that runs on a timetable.
 * It says WHAT a schedule must offer, not HOW it is stored.
 */
public interface Schedulable {
    List<LocalTime> getDepartures();

    /** The next departure after the given time, or null if none are left today. */
    LocalTime nextDeparture(LocalTime now);
}
