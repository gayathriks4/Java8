package org.example;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



public class CompletableFuturePractice {
     static ExecutorService excecutorService= Executors.newFixedThreadPool(10);


     public static void main(String[] args) throws Exception{
         User user=new User();
         user.setId(23);
         user.setName("gayathri");
         user.setBalance(249.45);
         CompletableFuture<User> getUser=CompletableFuture.supplyAsync(()->getUser(),excecutorService);

         CompletableFuture<Double> completableFutureUsd=CompletableFuture.supplyAsync(()->getUsd(user),excecutorService);
         CompletableFuture<Double> completableFutureINR=CompletableFuture.supplyAsync(()->getINR(user),excecutorService);
         CompletableFuture<Temp1> completableDetails=getUser.
                 thenCombine(completableFutureUsd,(user1,usd)-> {
                             if (user1 == null) {
                                 throw new RuntimeException("user details not available");
                             }
                             if (usd == null) {

                                 throw new RuntimeException("balance is zero");
                             }
                             return new Temp1(user1, usd);
                         }
                 ).exceptionally(ex->{
                     System.out.println("throws:"+ex.getMessage());
                     return null;
                 });
         CompletableFuture<AllDetail> convertedUser=completableDetails.thenCombine(completableFutureINR,((temp1, inr) -> new AllDetail(temp1.u(), temp1.usd(),inr)));

         CompletableFuture<Void> voidCompletableFuture = CompletableFuture.allOf(completableFutureINR,completableFutureUsd,completableDetails,convertedUser);
         voidCompletableFuture.join();
         completableFutureINR.acceptEither(completableFutureUsd,result->{
             System.out.println("first completes:"+result);
         });
         convertedUser=convertedUser.thenApply(detail->{
           return new AllDetail(detail.usr,
             detail.usd()+30.4, detail.inr+10);
         });
         System.out.println("user:"+ convertedUser.join());

         completableFutureINR.acceptEitherAsync(completableFutureUsd,res->{
             System.out.println("completes:"+res);
         });


     }
    record Temp1(User u,Double usd){}
    record AllDetail(User usr,double usd, double inr){

    }
     static User getUser()  {
         try{
             Thread.sleep(300);
         }
         catch(Exception e){
             System.out.println(e.getMessage());

         }

         return new User(23,"gayathri",300.40);
     }
     static double getUsd(User user){
         try{
             Thread.sleep(300);
         }
         catch(Exception e){
             System.out.println(e.getMessage());

         }
         return user.getBalance() *80.34;

     }
    static double getINR(User user){
        try{
            Thread.sleep(300);
        }
        catch(Exception e){
            System.out.println(e.getMessage());

        }
        return user.getBalance() *11;

    }


}
