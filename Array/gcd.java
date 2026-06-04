import java.util.*;
public class gcd{
         public static int checkFactor(int n1, int n2){

            if(n2==0){
                return n1;
            }

            return checkFactor(n2, n1%n2);
        }

    public static void main(String[] args){
        int num1 = 20;
        int num2 = 15;

        int result =1;

        // for(int i=1; i<=num1; i++){
        //     if(num1%i==0){
        //         int fact1=num1/i;
        //         for(int j=1; j<=num2; j++){
        //             if(num2%j==0){
        //                 int fact2=num2/j;

        //                 if(fact1== fact2){
        //                     result= result*fact1;
        //                 }

        //             }
        //         }
        //     }
        // }



        System.out.println(checkFactor(num1,num2));


   
       
    }
}