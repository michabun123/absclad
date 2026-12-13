package com.mnjlabs.sclad.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** A row of the remarks table: "הערות נזק" (damage) and "הערות כמות" (quantity) for a line number. */
@Entity
@Table(name = "tally_remark")
public class TallyRemark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private TallyReport report;

    @Column(nullable = false)
    private int lineNo;

    @Column(length = 500)
    private String damageRemark;

    @Column(length = 500)
    private String quantityRemark;

    public Long getId() { return id; }
    public TallyReport getReport() { return report; }
    void setReport(TallyReport report) { this.report = report; }
    public int getLineNo() { return lineNo; }
    public void setLineNo(int lineNo) { this.lineNo = lineNo; }
    public String getDamageRemark() { return damageRemark; }
    public void setDamageRemark(String damageRemark) { this.damageRemark = damageRemark; }
    public String getQuantityRemark() { return quantityRemark; }
    public void setQuantityRemark(String quantityRemark) { this.quantityRemark = quantityRemark; }
}
