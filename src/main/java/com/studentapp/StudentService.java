package com.studentapp;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class StudentService {

    private static final Gson gson = new Gson();
    private static final MediaType JSON = MediaType.get("application/json");

    // READ - Get all students
    public static List<Student> getAllStudents() throws IOException {
        Request request = SupabaseClient.getRequestBuilder("students?order=id.asc")
                .get()
                .build();

        try (Response response = SupabaseClient.getClient().newCall(request).execute()) {
            String body = response.body().string();
            Type listType = new TypeToken<List<Student>>(){}.getType();
            return gson.fromJson(body, listType);
        }
    }

    // CREATE - Add a new student
    public static Student addStudent(Student student) throws IOException {
        com.google.gson.Gson gsonExcludeId = new com.google.gson.GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .create();

        String json = gson.toJson(student);
        // Remove the id field from json before sending
        json = json.replaceAll(",?\"id\":\\d+", "").replaceAll("\\{,", "{");

        RequestBody body = RequestBody.create(json, JSON);

        Request request = SupabaseClient.getRequestBuilder("students")
                .post(body)
                .build();

        try (Response response = SupabaseClient.getClient().newCall(request).execute()) {
            String responseBody = response.body().string();
            responseBody = responseBody.trim();
            if (responseBody.startsWith("[")) {
                Student[] students = gson.fromJson(responseBody, Student[].class);
                return students[0];
            } else {
                return gson.fromJson(responseBody, Student.class);
            }
        }
    }
    // UPDATE - Edit an existing student
    public static void updateStudent(Student student) throws IOException {
        String json = gson.toJson(student);
        RequestBody body = RequestBody.create(json, JSON);

        Request request = SupabaseClient.getRequestBuilder("students?id=eq." + student.getId())
                .patch(body)
                .build();

        SupabaseClient.getClient().newCall(request).execute().close();
    }

    // DELETE - Remove a student by ID
    public static void deleteStudent(int id) throws IOException {
        Request request = SupabaseClient.getRequestBuilder("students?id=eq." + id)
                .delete()
                .build();

        SupabaseClient.getClient().newCall(request).execute().close();
    }
}