package smarttask.repository;
import java.util.*;
/** Generic repository contract. */
public interface Repository<T,ID>{ T save(T entity); Optional<T> findById(ID id); List<T> findAll(); boolean deleteById(ID id); }
