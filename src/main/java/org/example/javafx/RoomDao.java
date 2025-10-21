package org.example.javafx;
import java.util.Optional;

public interface RoomDao extends Dao<MyRoom>{
    Optional<MyRoom> findByRoom(long room);
    boolean existsByRoom(long room);
}
