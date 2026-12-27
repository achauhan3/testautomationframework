package com.org.taf.api.models;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.Objects;

/**
 * Request payload POJO for creating or updating a user via the ReqRes API.
 */
@JsonPropertyOrder({"name", "job"})
public class UserRequest {

    private String name;
    private String job;

    /**
     * Default no-argument constructor required for Jackson deserialization.
     */
    public UserRequest() {
    }

    /**
     * Creates a new user request payload.
     *
     * @param name user's name
     * @param job  user's job title
     */
    public UserRequest(String name, String job) {
        this.name = name;
        this.job = job;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    @Override
    public String toString() {
        return "UserRequest{"
                + "name='" + name + '\''
                + ", job='" + job + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserRequest)) {
            return false;
        }
        UserRequest that = (UserRequest) o;
        return Objects.equals(name, that.name) && Objects.equals(job, that.job);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, job);
    }
}
