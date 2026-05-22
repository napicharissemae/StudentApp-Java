package com.studentapp;

import com.google.gson.annotations.SerializedName;

public class Student {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("age")
    private int age;

    @SerializedName("course")
    private String course;

    @SerializedName("email")
    private String email;

    public Student() {}

    public Student(String name, int age, String course, String email) {
        this.name = name;
        this.age = age;
        this.course = course;
        this.email = email;
    }

    public int getId()        { return id; }
    public String getName()   { return name; }
    public int getAge()       { return age; }
    public String getCourse() { return course; }
    public String getEmail()  { return email; }

    public void setId(int id)           { this.id = id; }
    public void setName(String name)    { this.name = name; }
    public void setAge(int age)         { this.age = age; }
    public void setCourse(String course){ this.course = course; }
    public void setEmail(String email)  { this.email = email; }

    @Override
    public String toString() {
        return name + " | " + course + " | " + email;
    }
}