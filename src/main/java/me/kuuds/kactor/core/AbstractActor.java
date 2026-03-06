package me.kuuds.kactor.core;

public abstract class AbstractActor implements Actor {

    protected ActorContext context;
    
    @Deprecated
    protected ActorCtx ctx;

    @Override
    public void init(ActorCtx ctx) throws ActorException {
        this.ctx = ctx;
        start(new ActorCtxAdapter(ctx));
    }

    @Override
    public void start(ActorContext context) throws ActorException {
        this.context = context;
    }

    @Override
    public void stop() throws ActorException {
    }

    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // Bridge to legacy process method for backward compatibility
        if (message.getBody() instanceof ActorMsg legacyMsg) {
            return process(legacyMsg);
        }
        return false;
    }

    @Override
    public void onTimer(String timerId) {
    }

    @Override
    public ActorRef getActorRef() {
        if (context != null) {
            return context.getActorRef();
        }
        return ctx;
    }
}
