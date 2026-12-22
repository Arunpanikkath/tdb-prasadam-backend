package com.tdb.prasadam.item;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface ItemRepository extends JpaRepository<PrasadamItem, Long> {

    List<PrasadamItem> findByTempleIdOrderById(long templeId);

    Optional<PrasadamItem> findByIdAndTempleId(long id, long templeId);

    /** SELECT ... FOR UPDATE. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PrasadamItem> findAndLockByIdAndTempleId(long id, long templeId);
}
