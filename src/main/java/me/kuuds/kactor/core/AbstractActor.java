package me.kuuds.kactor.core;


public abstract class AbstractActor implements Actor {

    protected ActorCtx ctx;

    @Override
    public void init(ActorCtx ctx) throws ActorException {
        this.ctx = ctx;
    }

    @Override
    public ActorRef getActorRef() {
        return ctx;
    }
}
