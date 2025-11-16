package org.example;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.example.CompletableFutureExample.sleep;


public class Completableex2 {
    static ExecutorService excecutorService= Executors.newFixedThreadPool(10);


    public static void main(String[] args) throws Exception{
        CompletableFuture<Double> airlines1=CompletableFuture.supplyAsync(()->fetchA());
        CompletableFuture<Double> airlines2=CompletableFuture.supplyAsync(()->fetchB());
        CompletableFuture<Double> airlines3=CompletableFuture.supplyAsync(()->fetchC());
        //CompletableFuture.allOf(airlines1,airlines2,airlines3);
       CompletableFuture<Double> compared12=airlines1
                .applyToEither(airlines2,p->p)
                .thenApply(p->Math.min(airlines1.getNow(p),airlines2.getNow(p)));
       CompletableFuture<Double> compare3=compared12
               .applyToEither(airlines3,p->p)
               .thenApply(p->Math.min(compared12.getNow(p),airlines3.getNow(p)));


        CompletableFuture<Object> objectCompletableFuture = CompletableFuture.anyOf(airlines1, airlines2, airlines3);
        System.out.println(objectCompletableFuture.thenApply(result->compare3.join()).join());

    }
    static double fetchA(){
        sleep(500);
        return 219.58;
    }
    static double fetchB(){
        sleep(200);
        return 319.58;
    }
    static double fetchC(){
        sleep(300);
        return 216.58;
    }

}
