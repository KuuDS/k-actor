package me.kuuds.kactor.system;


import me.kuuds.kactor.core.ActorMsg;

public class AppInitMsg implements ActorMsg {

    public static final String APP_INIT_MSG = "AppInitMsg";

    @Override
    public String getMsgType() {
        return APP_INIT_MSG;
    }

}
