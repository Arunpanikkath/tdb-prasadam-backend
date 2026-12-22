package com.tdb.prasadam.temple;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Reference data, seeded by a Liquibase changeset. */
@Entity
public class Temple {

    @Id
    private Long id;

    private String name;

    protected Temple() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
