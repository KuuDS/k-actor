package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class RootActor<C extends ActorSystemContext> extends ContextAwareActor<C> {

    private final Logger log = LoggerFactory.getLogger(getClass());

    protected RootActor(C systemContext) {
        super(systemContext);
    }

    @Override
    public boolean process(ActorMsg msg) {
        if (msg instanceof ActorMessage) {
            ActorMessage<?> actorMsg = (ActorMessage<?>) msg;
            return onMessage(actorMsg);
        }
        return doProcess(msg);
    }

    @Override
    protected boolean doProcess(ActorMsg msg) {
        if (Objects.equals(msg.getMsgType(), AppInitMsg.APP_INIT_MSG)) {
            return true;
        } else {
            return processMsg(msg);
        }
    }

    @Override
    protected boolean doProcessMessage(ActorMessage<?> msg) {
        if (msg.getBody() instanceof AppInitMsg) {
            return true;
        } else {
            return processMsg(msg);
        }
    }

    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        log.debug("RootActor processing message: {}", message);
        if (message.getBody() instanceof AppInitMsg) {
            return true;
        } else {
            return processMsg(message);
        }
    }

    protected <T> boolean processMsg(ActorMessage<T> msg) {
        return true;
    }

    protected boolean processMsg(ActorMsg msg) {
        return true;
    }

    @Override
    public ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t) {
        log.error("Failed to process msg: {}", msg, t);
        return doProcessFailure(t);
    }
}
