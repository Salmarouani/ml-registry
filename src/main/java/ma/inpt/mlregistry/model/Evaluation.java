package ma.inpt.mlregistry.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "evaluations")
public class Evaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String metric;

    @Column(name = "metric_value", nullable = false)
    private double value;

    @Column(length = 100)
    private String datasetName;

    @Column(length = 500)
    private String comment;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private MLModel model;

    @Column(nullable = false, updatable = false)
    private Instant publishDate;

    public Evaluation() {}

    @PrePersist
    protected void onCreate() {
        if (publishDate == null) publishDate = Instant.now();
    }

    public UUID getId() { return id; }
    public String getMetric() { return metric; }
    public void setMetric(String metric) { this.metric = metric; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public MLModel getModel() { return model; }
    public void setModel(MLModel model) { this.model = model; }
    public Instant getPublishDate() { return publishDate; }
}
