package me.kuuds.kactor.examples;

import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.DefaultActorSystem;

public class HelloWorldActor extends AbstractActor {
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        System.out.println("HelloWorldActor 收到消息: " + message.getBody());
        return true;
    }
    
    @Override
    public boolean process(ActorMsg msg) {
        return onMessage(ActorMessage.builder().body(msg).build());
    }
    
    public static void main(String[] args) throws InterruptedException {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        system.createDispatcher("hello-dispatcher", 
            java.util.concurrent.Executors.newSingleThreadExecutor());
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("hello-world-actor");
            }
            
            @Override
            public Actor createActor() {
                return new HelloWorldActor();
            }
        };
        
        ActorRef actorRef = system.createRootActor("hello-dispatcher", creator);
        
        Thread.sleep(100);
        
        actorRef.tell(ActorMessage.<String>builder()
            .body("Hello, World!")
            .build());
        
        actorRef.tell(ActorMessage.<String>builder()
            .body("Welcome to K-Actor!")
            .build());
        
        Thread.sleep(500);
        
        system.stop();
        
        System.out.println("HelloWorldActor 示例执行完成");
    }
}