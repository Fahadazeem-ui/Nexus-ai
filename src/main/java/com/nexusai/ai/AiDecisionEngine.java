package com.nexusai.ai;

import com.nexusai.config.NexusConfig;
import com.nexusai.memory.MemoryStore;
import java.util.concurrent.CompletableFuture;

public final class AiDecisionEngine {
    private final NexusConfig c; private final BackendClient backend; private final MemoryStore memory; private final ActionValidator validator;
    public AiDecisionEngine(NexusConfig c,BackendClient b,MemoryStore m){this.c=c;this.backend=b;this.memory=m;this.validator=new ActionValidator(c);}
    public CompletableFuture<DecisionResponse> decide(DecisionRequest r){
        memory.record("chat", r.actor()+": "+r.message());
        return backend.decide(r).thenApply(validator::validate).thenApply(d->{ if(d.text()!=null&&!d.text().isBlank()) memory.record("reply",c.botName()+": "+d.text()); return d; });
    }
    public String backendState(){return backend.state();}
}
