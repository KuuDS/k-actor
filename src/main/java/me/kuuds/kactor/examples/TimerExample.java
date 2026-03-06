package me.kuuds.kactor.examples;

import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.DefaultActorSystem;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;

public class TimerExample {
    
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);
        
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        system.createDispatcher("timer-dispatcher", 
            java.util.concurrent.Executors.newSingleThreadExecutor());
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("timer-actor");
            }
            
            @Override
            public Actor createActor() {
                return new TimerActor(5, latch);
            }
        };
        
        system.createRootActor("timer-dispatcher", creator);
        
        latch.await(3, TimeUnit.SECONDS);
        
        Thread.sleep(200);
        
        system.stop();
        
        System.out.println("TimerExample 执行完成");
    }
}