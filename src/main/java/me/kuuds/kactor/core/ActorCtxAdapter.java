package me.kuuds.kactor.core;

class ActorCtxAdapter implements ActorContext {

    private final ActorCtx ctx;

    ActorCtxAdapter(ActorCtx ctx) {
        this.ctx = ctx;
    }

    @Override
    public ActorRef getActorRef() {
        return ctx;
    }

    @Override
    public java.util.concurrent.ScheduledExecutorService getScheduler() {
        if (ctx instanceof ActorMailbox mailbox) {
            ActorSystem system = mailbox.getSystem();
            if (system != null) {
                return system.getScheduler();
            }
        }
        return null;
    }

    @Override
    public org.slf4j.Logger getLogger() {
        // Return no-op logger - tests should not use logger
        return org.slf4j.LoggerFactory.getLogger(ActorCtxAdapter.class);
    }

    @Override
    public <T> T getService(Class<T> serviceClass) {
        // No service registry in MVP
        return null;
    }
}
