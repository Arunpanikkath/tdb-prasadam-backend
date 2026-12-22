package com.tdb.prasadam.item;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<PrasadamItem, Long> {

    List<PrasadamItem> findByTempleIdOrderById(long templeId);

    Optional<PrasadamItem> findByIdAndTempleId(long id, long templeId);

    List<PrasadamItem> findByTempleIdAndIdIn(long templeId, Collection<Long> ids);
}
