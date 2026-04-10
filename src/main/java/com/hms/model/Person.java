package com.hms.model;

/**
 * Abstract base class representing any person in the hospital system.
 * Demonstrates: Abstraction, Encapsulation, Inheritance (base for Patient & Doctor).
 */
public abstract class Person {

    private String id;
    private String name;
    private String phone;
    private Gender gender;

    /** Enum for type-safe gender representation */
    public enum Gender {
        MALE, FEMALE, OTHER
    }

    // ───────────────────────── Constructors ─────────────────────────

    protected Person() {
        // Default constructor for flexibility
    }

    protected Person(String id, String name, String phone, Gender gender) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.gender = gender;
    }

    // ───────────────────────── Abstract Method ─────────────────────────

    /**
     * Returns a role-specific summary. Subclasses provide their own implementation.
     * Demonstrates: Polymorphism through abstract methods.
     */
    public abstract String getRoleSummary();

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    // ───────────────────────── Object Overrides ─────────────────────────

    @Override
    public String toString() {
        return "%s [%s] — %s (%s)".formatted(name, id, phone, gender);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Person other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
