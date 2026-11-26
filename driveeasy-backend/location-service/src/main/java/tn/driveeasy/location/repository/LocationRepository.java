package tn.driveeasy.location.repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import tn.driveeasy.location.model.Location;
@Repository
public class LocationRepository {
    private final Map<Long,Location> locations=new ConcurrentHashMap<>();
    private final AtomicLong sequence=new AtomicLong();
    public List<Location> findAll(){return new ArrayList<>(locations.values());}
    public Optional<Location> findById(Long id){return Optional.ofNullable(locations.get(id));}
    public Location save(Location l){if(l.getId()==null)l.setId(sequence.incrementAndGet());locations.put(l.getId(),l);return l;}
}
