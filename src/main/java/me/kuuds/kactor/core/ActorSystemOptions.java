package me.kuuds.kactor.core;

public class ActorSystemOptions {

    private final int actorThroughput;
    private final int schedulerPoolSize;
    private final int maxActorInitAttempts;

    public ActorSystemOptions(int actorThroughput, int schedulerPoolSize, int maxActorInitAttempts) {
        this.actorThroughput = actorThroughput;
        this.schedulerPoolSize = schedulerPoolSize;
        this.maxActorInitAttempts = maxActorInitAttempts;
    }

    public int getActorThroughput() {
        return actorThroughput;
    }

    public int getSchedulerPoolSize() {
        return schedulerPoolSize;
    }

    public int getMaxActorInitAttempts() {
        return maxActorInitAttempts;
    }
}
