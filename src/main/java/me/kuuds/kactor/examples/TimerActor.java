package me.kuuds.kactor.examples;

import me.kuuds.kactor.core.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class TimerActor extends AbstractActor {
    
    private int tickCount = 0;
    private final int maxTicks;
    private final CountDownLatch latch;
    
    public TimerActor(int maxTicks, CountDownLatch latch) {
        this.maxTicks = maxTicks;
        this.latch = latch;
    }
    
    @Override
    public void start(ActorContext context) throws ActorException {
        super.start(context);
        
        context.getLogger().info("TimerActor started, scheduling periodic task");
        
        context.getScheduler().scheduleAtFixedRate(() -> {
            context.getActorRef().tell(ActorMessage.<Void>builder()
                .body(null)
                .deliveryOptions(new DeliveryOptions(-1, 0, "tick"))
                .build());
        }, 0, 100, TimeUnit.MILLISECONDS);
        
        context.getScheduler().schedule(() -> {
            context.getActorRef().tell(ActorMessage.<Void>builder()
                .body(null)
                .deliveryOptions(new DeliveryOptions(-1, 0, "delayed-task"))
                .build());
        }, 500, TimeUnit.MILLISECONDS);
    }
    
    @Override
    public void onTimer(String timerId) {
        if ("tick".equals(timerId)) {
            tickCount++;
            context.getLogger().info("Timer tick: {}", tickCount);
            
            if (tickCount >= maxTicks) {
                context.getLogger().info("Reached max ticks, stopping");
                latch.countDown();
            }
        } else if ("delayed-task".equals(timerId)) {
            context.getLogger().info("Delayed task executed after 500ms");
            latch.countDown();
        }
    }
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        return true;
    }
    
    @Override
    public boolean process(ActorMsg msg) {
        return onMessage(ActorMessage.builder().body(msg).build());
    }
    
    @Override
    public void stop() throws ActorException {
        context.getLogger().info("TimerActor stopped after {} ticks", tickCount);
    }
}