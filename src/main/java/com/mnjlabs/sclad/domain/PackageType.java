package com.mnjlabs.sclad.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * "סוג אריזה" managed by the admin. The {@code code} (CASE, PAL, CAGE…) is what report lines store, so it never
 * changes after creation; the display name, icon and default quantity per load can.
 */
@Entity
@Table(name = "package_type")
public class PackageType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20, updatable = false)
    private String code;

    @Column(length = 60)
    private String name;            // Hebrew (main) name

    @Column(name = "name_en", length = 60)
    private String nameEn;          // shown on English screens; null = the Hebrew name

    @Column(name = "name_ru", length = 60)
    private String nameRu;          // shown on Russian screens; null = the Hebrew name

    @Column(length = 40)
    private String icon;

    private Integer defaultQty;     // packages per load suggested when this type is chosen (null = global default)

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getNameRu() { return nameRu; }
    public void setNameRu(String nameRu) { this.nameRu = nameRu; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Integer getDefaultQty() { return defaultQty; }
    public void setDefaultQty(Integer defaultQty) { this.defaultQty = defaultQty; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
