package com.kaamkaaj.core.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "category")
public class Category {

    @Id
    private String id;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_hi", nullable = false)
    private String nameHi;

    @Column(name = "icon_key")
    private String iconKey;

    @Column(nullable = false)
    private boolean active = true;

    protected Category() {}

    public Category(String id, String nameEn, String nameHi, String iconKey) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameHi = nameHi;
        this.iconKey = iconKey;
    }

    public String getId() { return id; }
    public String getNameEn() { return nameEn; }
    public String getNameHi() { return nameHi; }
    public String getIconKey() { return iconKey; }
    public boolean isActive() { return active; }
}
