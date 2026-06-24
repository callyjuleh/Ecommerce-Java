package src.model;

public class Category {
    private int id;
    private String name;
    private String description;

    public Category() {}
    public Category(int id, String name, String description) { this.id = id; this.name = name; this.description = description;}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category)) return false;
        Category p = (Category) o;
        return id == p.id;
    }
}
