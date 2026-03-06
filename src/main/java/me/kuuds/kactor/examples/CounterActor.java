package me.kuuds.kactor.examples;

import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.DefaultActorSystem;
import java.util.concurrent.atomic.AtomicInteger;

public class CounterActor extends AbstractActor {
    
    private final AtomicInteger counter = new AtomicInteger(0);
    
    @Override
    public void start(ActorContext context) throws ActorException {
        super.start(context);
        context.getLogger().info("CounterActor started with initial value: {}", counter.get());
    }
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        String body = message.getBody().toString();
        
        if ("increment".equals(body)) {
            int newValue = counter.incrementAndGet();
            context.getLogger().info("Counter incremented to: {}", newValue);
            
        } else if ("decrement".equals(body)) {
            int newValue = counter.decrementAndGet();
            context.getLogger().info("Counter decremented to: {}", newValue);
            
        } else if ("reset".equals(body)) {
            counter.set(0);
            context.getLogger().info("Counter reset to: 0");
            
        } else if ("get".equals(body)) {
            context.getLogger().info("Current counter value: {}", counter.get());
        }
        
        return true;
    }
    
    @Override
    public boolean process(ActorMsg msg) {
        return onMessage(ActorMessage.builder().body(msg).build());
    }
    
    @Override
    public void stop() throws ActorException {
        context.getLogger().info("CounterActor stopped. Final value: {}", counter.get());
    }
    
    public static void main(String[] args) throws InterruptedException {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        system.createDispatcher("counter-dispatcher", 
            java.util.concurrent.Executors.newSingleThreadExecutor());
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("counter-actor");
            }
            
            @Override
            public Actor createActor() {
                return new CounterActor();
            }
        };
        
        ActorRef actorRef = system.createRootActor("counter-dispatcher", creator);
        
        Thread.sleep(100);
        
        actorRef.tell(ActorMessage.<String>builder().body("increment").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("increment").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("increment").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("get").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("decrement").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("get").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("reset").build());
        Thread.sleep(50);
        
        actorRef.tell(ActorMessage.<String>builder().body("get").build());
        Thread.sleep(100);
        
        system.stop();
        
        System.out.println("CounterActor 示例执行完成");
    }
}