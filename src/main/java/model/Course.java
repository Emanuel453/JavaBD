package model;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "workload_hours", nullable = false)
    private int workloadHours;

    public Course() {
    }

    public Course(String name, String description, int workloadHours) {
        this.name = name;
        this.description = description;
        this.workloadHours = workloadHours;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getWorkloadHours() { return workloadHours; }
    public void setWorkloadHours(int workloadHours) { this.workloadHours = workloadHours; }

    @Override
    public String toString() {
        return "Course{id=" + id + ", name='" + name + "', description='" + description
                + "', workloadHours=" + workloadHours + "h}";
    }
}
