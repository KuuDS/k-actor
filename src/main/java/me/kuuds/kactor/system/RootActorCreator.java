package me.kuuds.kactor.system;

import me.kuuds.kactor.core.Actor;
import me.kuuds.kactor.core.ActorId;
import me.kuuds.kactor.core.ActorSystemContext;
import me.kuuds.kactor.core.StringActorId;

public class RootActorCreator extends ContextBasedCreator {

    public static final String APP_ACTOR_ID = "ROOT_ACTOR";

    public RootActorCreator(ActorSystemContext context) {
        super(context);
    }

    @Override
    public ActorId createActorId() {
        return new StringActorId(APP_ACTOR_ID);
    }

    @Override
    public Actor createActor() {
        return new RootActor(context);
    }

}
