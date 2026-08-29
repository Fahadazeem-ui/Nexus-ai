package com.nexusai.ai;

import com.nexusai.config.NexusConfig;
import com.nexusai.util.Json;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.*;

public final class BackendClient implements AutoCloseable {
    private final NexusConfig c;
    private final HttpClient http;
    private final CircuitBreaker breaker = new CircuitBreaker(4, 15_000);
    private final ExecutorService executor = Executors.newFixedThreadPool(2, r -> { Thread t=new Thread(r,"nexus-backend"); t.setDaemon(true); return t; });
    public BackendClient(NexusConfig c){ this.c=c; this.http=HttpClient.newBuilder().connectTimeout(Duration.ofMillis(c.connectTimeoutMs())).executor(executor).build(); }
    public CompletableFuture<DecisionResponse> decide(DecisionRequest req){
        if(!c.backendEnabled() || !breaker.allow()) return CompletableFuture.completedFuture(DecisionResponse.fallback("brain offline for a moment"));
        String body = "{\"actor\":"+Json.quote(req.actor())+",\"message\":"+Json.quote(req.message())+",\"world\":"+Json.quote(req.worldSnapshot())+",\"personality\":"+Json.quote(c.personalitySummary())+",\"model\":"+Json.quote(c.aiModel())+"}";
        HttpRequest r=HttpRequest.newBuilder(URI.create(c.backendUrl()+"/v1/decide")).timeout(Duration.ofMillis(c.requestTimeoutMs())).header("Content-Type","application/json").header("X-Nexus-Secret", c.sharedSecret()).POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return sendWithRetry(r, c.maxRetries()).thenApply(s->{ breaker.success(); return parse(s); }).exceptionally(ex->{ breaker.failure(); return DecisionResponse.fallback("my brain lagged lol"); });
    }
    private CompletableFuture<String> sendWithRetry(HttpRequest r,int left){ return http.sendAsync(r,HttpResponse.BodyHandlers.ofString()).thenCompose(x->{ if(x.statusCode()>=200 && x.statusCode()<300)return CompletableFuture.completedFuture(x.body()); if((x.statusCode()==429||x.statusCode()>=500)&&left>0) return CompletableFuture.supplyAsync(() -> null, CompletableFuture.delayedExecutor(400L*(c.maxRetries()-left+1), TimeUnit.MILLISECONDS, executor)).thenCompose(v->sendWithRetry(r,left-1)); return CompletableFuture.failedFuture(new IllegalStateException("HTTP "+x.statusCode())); }); }
    private DecisionResponse parse(String s){
        String intent=Json.str(s,"intent","CHAT"); String text=Json.str(s,"text",""); String target=Json.str(s,"targetPlayer",null); int delay=Json.integer(s,"delayMs",800); double conf=Json.number(s,"confidence",.5); String reason=Json.str(s,"reason","backend");
        Intent i; try{i=Intent.valueOf(intent.toUpperCase());}catch(Exception e){i=Intent.CHAT;}
        return new DecisionResponse(i,target,text,delay,conf,reason);
    }
    public String state(){ return breaker.state(); }
    @Override public void close(){executor.shutdownNow();}
}
