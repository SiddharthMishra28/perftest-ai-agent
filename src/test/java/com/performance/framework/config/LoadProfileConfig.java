package com.performance.framework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoadProfileConfig {

    private String type = "constant";
    private List<Stage> stages;
    private int users = 10;
    private int rampUpDuration = 10;
    private int steadyDuration = 60;
    private int rampDownDuration = 10;
    private double usersPerSecond = 1.0;
    private int spikeMultiplier = 5;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public List<Stage> getStages() { return stages; }
    public void setStages(List<Stage> stages) { this.stages = stages; }
    public int getUsers() { return users; }
    public void setUsers(int users) { this.users = users; }
    public int getRampUpDuration() { return rampUpDuration; }
    public void setRampUpDuration(int rampUpDuration) { this.rampUpDuration = rampUpDuration; }
    public int getSteadyDuration() { return steadyDuration; }
    public void setSteadyDuration(int steadyDuration) { this.steadyDuration = steadyDuration; }
    public int getRampDownDuration() { return rampDownDuration; }
    public void setRampDownDuration(int rampDownDuration) { this.rampDownDuration = rampDownDuration; }
    public double getUsersPerSecond() { return usersPerSecond; }
    public void setUsersPerSecond(double usersPerSecond) { this.usersPerSecond = usersPerSecond; }
    public int getSpikeMultiplier() { return spikeMultiplier; }
    public void setSpikeMultiplier(int spikeMultiplier) { this.spikeMultiplier = spikeMultiplier; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Stage {
        private int users;
        private double usersPerSecond;
        private int duration;

        public int getUsers() { return users; }
        public void setUsers(int users) { this.users = users; }
        public double getUsersPerSecond() { return usersPerSecond; }
        public void setUsersPerSecond(double usersPerSecond) { this.usersPerSecond = usersPerSecond; }
        public int getDuration() { return duration; }
        public void setDuration(int duration) { this.duration = duration; }
    }
}
