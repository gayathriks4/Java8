package org.example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Array {
    int[] a ={1,2,3,4,5};
    int[] c={3,4,5,4,6};
    String[] as={"bn","bed","for","in","for","for"};
    String[] query={"for","in"};
    int[] asres={0,0};
    int d=1;
    int apoint=0;int bpoint=0;
    int[] b=new int[a.length];
    public void leftRotate() {
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < a.length; i++) {
                b[i] = a[(i + d) % (a.length)];
            }
            a = Arrays.copyOf(b, 5);
            for (int i = 0; i < b.length; i++) {
                System.out.println(b[i]);
            }

        }
    }
        public void rightRotate() {
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= a.length-1; i++) {

                    b[i] = a[((i - d)+a.length) % (a.length)];



                }
                a= Arrays.copyOf(b,5);


            }
            for (int i = 0; i < b.length; i++) {
                System.out.println(b[i]);
            }
    }

    public void compareArray(){
        if(a.length==c.length){
            for(int i=0;i<a.length;i++){
                if(a[i]<c[i]){
                    System.out.println(bpoint+":"+c[i]);
                    bpoint++;
                }
               else if(a[i]>c[i])
                    System.out.println(apoint);
                    apoint++;

        }
        }
        else{
            System.out.println("cant compare since it is not equal array");
        }
        System.out.println("a points:"+apoint+" b points:"+bpoint);

        }

        public void queries(){
        for(int i=0;i<query.length;i++){
            String queryy=query[i];
            for(int j=0;j<as.length;j++){
                if(as[j].equalsIgnoreCase(queryy))
                   asres[i]= ++asres[i];

            }
        }
        Arrays.stream(asres).forEach(a-> System.out.println(a));

        }

//        public int longestUniqueSubString(String s){
//         int start=0,maxUnique=0;
//            Map<Character,Integer> mapUnique=new HashMap<>();
//         for(int end=0;end<s.length();end++){
//             mapUnique.put(s.charAt(end),mapUnique.getOrDefault(s.charAt(end),0)+1);
//             while(mapUnique.containsKey(s.charAt(end))){
//
//             }
//
//         }
//        }


}
